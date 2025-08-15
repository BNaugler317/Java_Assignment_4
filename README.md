# Java_Assignment_4

# D&D Character Generator (Swing)

A simple **Java Swing** application for generating Dungeons & Dragons characters.  
This project lets you quickly create a D&D character with basic information such as:

- **Name**
- **Race** (with racial bonuses applied)
- **Class** (with standard ability score assignment)
- **Ability Scores** (STR, DEX, CON, INT, WIS, CHA)
- **Alignment**
- **Background**
- **Equipment**
- A **Summary** view showing the character’s stats, AC, and speed

This is a **minimum viable product** (MVP) designed for quick character creation and testing.  
Future improvements may include skills, spells, and a complete character sheet.

---

## 📦 Requirements

- **Java 17** or newer (recommended)
- A terminal (macOS, Linux, or Windows)

---

## 🚀 Running the App

### 1️⃣ Compile the project
From the project root directory:
```bash
javac -d out $(find src/main/java -name "*.java")
file is already complied it will launch from Java_Assignmet_4 directory with command java DnD