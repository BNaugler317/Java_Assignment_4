package com.example.dnd;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().createAndShow());
    }

    private final CharacterSheet character = new CharacterSheet();

    private JComboBox<Race> raceBox;
    private JComboBox<DnDClass> classBox;
    private JTextField nameField;
    private JTextArea backgroundArea;
    private JComboBox<String> alignmentBox;
    private JTable abilityTable;
    private JLabel modStr;
    private JLabel modDex;
    private JLabel modCon;
    private JLabel modInt;
    private JLabel modWis;
    private JLabel modCha;
    private JTextArea summaryArea;

    private void createAndShow() {
        JFrame frame = new JFrame("D&D Character Generator (Swing)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Basics", basicsPanel());
        tabs.add("Abilities", abilitiesPanel());
        tabs.add("Equipment", equipmentPanel());
        tabs.add("Summary", summaryPanel());

        frame.setJMenuBar(menuBar(frame));
        frame.add(tabs);
        frame.setVisible(true);
    }

    private JMenuBar menuBar(JFrame frame) {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");

        JMenuItem newChar = new JMenuItem(new AbstractAction("New Character") {
            @Override public void actionPerformed(ActionEvent e) {
                resetCharacter();
            }
        });
        JMenuItem save = new JMenuItem(new AbstractAction("Export to JSON...") {
            @Override public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new File(character.name.replaceAll("\\s+","_") + ".json"));
                if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                    try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
                        fw.write(CharacterIO.toJson(character));
                        JOptionPane.showMessageDialog(frame, "Saved!");
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(frame, "Save failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        JMenuItem quit = new JMenuItem(new AbstractAction("Quit") {
            @Override public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        file.add(newChar);
        file.add(save);
        file.addSeparator();
        file.add(quit);
        bar.add(file);
        return bar;
    }

    private JPanel basicsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(16,16,16,16));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;

        form.add(new JLabel("Name:"), c);
        c.gridx = 1;
        nameField = new JTextField(20);
        nameField.getDocument().addDocumentListener(SimpleDoc.onChange(() -> {
            character.name = nameField.getText();
            refreshSummary();
        }));
        form.add(nameField, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("Race:"), c);
        c.gridx = 1;
        raceBox = new JComboBox<>(new DefaultComboBoxModel<>(Data.races().toArray(new Race[0])));
        raceBox.addActionListener(e -> {
            character.race = (Race) raceBox.getSelectedItem();
            character.setAbilitiesFromMap(
                CharacterCalc.applyRaceBonuses(
                    character.abilitiesMap(),
                    character.race.name,
                    null,
                    null
            )
        );
        refreshAbilitiesTable();
        refreshSummary();

        });
        form.add(raceBox, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("Class:"), c);
        c.gridx = 1;
        classBox = new JComboBox<>(new DefaultComboBoxModel<>(Data.classes().toArray(new DnDClass[0])));
        classBox.addActionListener(e -> {
            character.dndClass = (DnDClass) classBox.getSelectedItem();
            character.setAbilitiesFromMap(
                CharacterCalc.autoAssignStandardArray(character.dndClass.name)
        );
        refreshAbilitiesTable();
        refreshSummary();

        });
        form.add(classBox, c);

        c.gridx = 0; c.gridy++;
        form.add(new JLabel("Alignment:"), c);
        c.gridx = 1;
        alignmentBox = new JComboBox<>(new String[] {
                "Lawful Good","Neutral Good","Chaotic Good",
                "Lawful Neutral","True Neutral","Chaotic Neutral",
                "Lawful Evil","Neutral Evil","Chaotic Evil"
        });
        alignmentBox.addActionListener(e -> {
            character.alignment = (String) alignmentBox.getSelectedItem();
            refreshSummary();
        });
        form.add(alignmentBox, c);

        c.gridx = 0; c.gridy++;
        c.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Background / Notes:"), c);
        c.gridx = 1;
        backgroundArea = new JTextArea(6, 22);
        backgroundArea.setLineWrap(true);
        backgroundArea.setWrapStyleWord(true);
        backgroundArea.getDocument().addDocumentListener(SimpleDoc.onChange(() -> {
            character.background = backgroundArea.getText();
            refreshSummary();
        }));
        form.add(new JScrollPane(backgroundArea), c);

        p.add(form, BorderLayout.NORTH);
        return p;
    }

    private JPanel abilitiesPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(16,16,16,16));

        String[] cols = {"Ability", "Score"};
        Object[][] rows = {
                {"STR", 10},
                {"DEX", 10},
                {"CON", 10},
                {"INT", 10},
                {"WIS", 10},
                {"CHA", 10},
        };
        DefaultTableModel model = new DefaultTableModel(rows, cols) {
            @Override public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 1 ? Integer.class : String.class;
            }
        };
        abilityTable = new JTable(model);
        abilityTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        abilityTable.getModel().addTableModelListener(e -> {
            character.abilities = readAbilitiesFromTable();
            refreshMods();
            refreshSummary();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton roll46 = new JButton("Roll 4d6 drop lowest");
        roll46.addActionListener(e -> {
            List<Integer> rolled = Dice.rollSixScores();
            setAbilitiesToList(rolled);
        });
        JButton standardArray = new JButton("Use Standard Array");
        standardArray.addActionListener(e -> {
            Map<String,Integer> base = CharacterCalc.autoAssignStandardArray(character.dndClass.name);
            Map<String,Integer> withRace = CharacterCalc.applyRaceBonuses(base, character.race.name, null, null);
            character.setAbilitiesFromMap(withRace);
            refreshAbilitiesTable();
            refreshSummary();
            
        });
        JButton pointBuy = new JButton("Reset to 10s");
        pointBuy.addActionListener(e -> {
            setAbilitiesToList(Arrays.asList(10,10,10,10,10,10));
        });
        buttons.add(roll46); buttons.add(standardArray); buttons.add(pointBuy);

        JPanel mods = new JPanel(new GridLayout(2, 6, 8, 8));
        modStr = new JLabel(); modDex = new JLabel(); modCon = new JLabel();
        modInt = new JLabel(); modWis = new JLabel(); modCha = new JLabel();
        mods.add(new JLabel("STR mod", SwingConstants.CENTER));
        mods.add(new JLabel("DEX mod", SwingConstants.CENTER));
        mods.add(new JLabel("CON mod", SwingConstants.CENTER));
        mods.add(new JLabel("INT mod", SwingConstants.CENTER));
        mods.add(new JLabel("WIS mod", SwingConstants.CENTER));
        mods.add(new JLabel("CHA mod", SwingConstants.CENTER));
        mods.add(modStr); mods.add(modDex); mods.add(modCon);
        mods.add(modInt); mods.add(modWis); mods.add(modCha);

        p.add(new JScrollPane(abilityTable), BorderLayout.CENTER);
        p.add(buttons, BorderLayout.NORTH);
        p.add(mods, BorderLayout.SOUTH);

        refreshMods();
        return p;
    }

    private JPanel equipmentPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(16,16,16,16));

        JPanel left = new JPanel(new BorderLayout());
        left.add(new JLabel("Available Equipment (by class proficiency):"), BorderLayout.NORTH);
        DefaultListModel<Equipment> availModel = new DefaultListModel<>();
        JList<Equipment> available = new JList<>(availModel);
        available.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        left.add(new JScrollPane(available), BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout());
        right.add(new JLabel("Chosen Equipment:"), BorderLayout.NORTH);
        DefaultListModel<Equipment> chosenModel = new DefaultListModel<>();
        JList<Equipment> chosen = new JList<>(chosenModel);
        right.add(new JScrollPane(chosen), BorderLayout.CENTER);

        JButton add = new JButton(">>");
        add.addActionListener(e -> {
            for (Equipment eq : available.getSelectedValuesList()) {
                if (!chosenModel.contains(eq)) chosenModel.addElement(eq);
            }
            character.equipment = Collections.list(chosenModel.elements());
            refreshSummary();
        });
        JButton remove = new JButton("<<");
        remove.addActionListener(e -> {
            for (Equipment eq : chosen.getSelectedValuesList()) {
                chosenModel.removeElement(eq);
            }
            character.equipment = Collections.list(chosenModel.elements());
            refreshSummary();
        });
        JPanel mid = new JPanel(new GridLayout(2,1,8,8));
        mid.add(add); mid.add(remove);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.5);
        p.add(split, BorderLayout.CENTER);
        p.add(mid, BorderLayout.EAST);

        // Refresh available items when class changes
        classBox.addActionListener(e -> {
            availModel.clear();
            DnDClass dc = (DnDClass) classBox.getSelectedItem();
            if (dc != null) {
                for (Equipment eq : Data.equipment()) {
                    if (dc.proficiencies.contains(eq.category)) {
                        availModel.addElement(eq);
                    }
                }
            }
        });
        // initialize once
        classBox.getActionListeners()[0].actionPerformed(null);

        return p;
    }

    private JPanel summaryPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(16,16,16,16));
        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        p.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        refreshSummary();
        return p;
    }

    private void refreshMods() {
        AbilityScores a = character.abilities;
        modStr.setText(fmtMod(a.mod(a.STR)));
        modDex.setText(fmtMod(a.mod(a.DEX)));
        modCon.setText(fmtMod(a.mod(a.CON)));
        modInt.setText(fmtMod(a.mod(a.INT)));
        modWis.setText(fmtMod(a.mod(a.WIS)));
        modCha.setText(fmtMod(a.mod(a.CHA)));
    }
    private String fmtMod(int m) {
        return (m>=0?"+":"") + m;
    }

    private void refreshSummary() {
        int speed = CharacterCalc.computeSpeed(character.race.name);

        // These will depend on your current UI state
        String armorName = ""; // TODO: pull from chosen equipment list
        boolean hasShield = false; // TODO: detect if shield chosen
        int ac = CharacterCalc.computeAC(
            armorName,
            hasShield,
            character.abilitiesMap(),
            character.dndClass.name
        );

        summaryArea.setText(CharacterIO.toPrettyText(character)
            + "\nSpeed: " + speed + " ft"
            + "\nAC: " + ac);
    }

    private void refreshAbilitiesTable() {
        AbilityScores a = character.abilities;
        for (int r=0;r<6;r++) {
            int s = switch (r) {
                case 0 -> a.STR;
                case 1 -> a.DEX;
                case 2 -> a.CON;
                case 3 -> a.INT;
                case 4 -> a.WIS;
                default -> a.CHA;
            };
            abilityTable.setValueAt(s, r, 1);
        }
        refreshMods();
    }

    private AbilityScores readAbilitiesFromTable() {
        AbilityScores a = new AbilityScores();
        a.STR = parseInt(abilityTable.getValueAt(0,1));
        a.DEX = parseInt(abilityTable.getValueAt(1,1));
        a.CON = parseInt(abilityTable.getValueAt(2,1));
        a.INT = parseInt(abilityTable.getValueAt(3,1));
        a.WIS = parseInt(abilityTable.getValueAt(4,1));
        a.CHA = parseInt(abilityTable.getValueAt(5,1));

        // NOTE: do NOT apply race here anymore — we do it in the raceBox listener

        character.abilities = a;

        return a;
    }

    private int parseInt(Object o) {
        if (o == null) return 10;
        if (o instanceof Integer i) return i;
        try { return Integer.parseInt(o.toString()); } catch (Exception e) { return 10; }
    }

    private void setAbilitiesToList(List<Integer> six) {
        // Assign in STR, DEX, CON, INT, WIS, CHA order.
        for (int i=0;i<6;i++) {
            abilityTable.setValueAt(six.get(i), i, 1);
        }
        // Reapply race after changing base scores
        character.abilities = readAbilitiesFromTable();
        refreshSummary();
    }

    private void applyRacialBonuses() {
        if (character.abilities == null) character.abilities = new AbilityScores();
        if (character.race != null) {
            character.abilities = character.abilities.withBonuses(character.race.abilityBonuses);
        }
    }

    private void resetCharacter() {
        character.reset();
        nameField.setText("");
        raceBox.setSelectedIndex(0);
        classBox.setSelectedIndex(0);
        alignmentBox.setSelectedIndex(3); // True Neutral
        backgroundArea.setText("");
        setAbilitiesToList(Arrays.asList(10,10,10,10,10,10));
        refreshSummary();
    }
}
