# 🏢 HR Manager Pro — Java Swing

Application de gestion RH complète avec design premium claire (style CSS moderne).

---

## 🚀 Lancement rapide

### Windows
```
Double-cliquer sur : build_and_run.bat
```

### Linux / Mac
```bash
chmod +x build_and_run.sh
./build_and_run.sh
```

### Manuel
```bash
mkdir bin
javac -encoding UTF-8 -d bin src/*.java
java -Dfile.encoding=UTF-8 -cp bin Main
```

**Prérequis :** Java 17+ installé (`java -version`)

---

## 🪟 Les 7 fenêtres

| # | Fenêtre | Fonctionnalités |
|---|---------|-----------------|
| 1 | **Tableau de bord** | KPI cards, bar chart budgets, top salaires avec barres |
| 2 | **Employés** | Table CRUD complète, filtres, recherche live, export CSV |
| 3 | **Statistiques** | Donut chart, histogramme, courbe d'évolution 6 mois |
| 4 | **Simulation** | Actions embauche/augmentation/départ, impact budgétaire |
| 5 | **Historique** | Logs filtrés avec avant/après colorés |
| 6 | **Utilisateurs** | Session, permissions toggles, liste comptes |
| 7 | **Alertes** | Notifications système colorées par type |

---

## 🎨 Design premium

- Fond blanc clair `#FFFFFF` / gris doux `#F4F6FB`
- Typographie **Segoe UI** + **Consolas** (mono)
- Boutons arrondis avec ombre portée et hover animé
- KPI cards avec icône colorée et barre d'accent
- Sidebar avec indicateur actif bleu
- Graphiques 100% custom (Swing 2D)
- Toast notifications flottantes animées
- Tableaux avec lignes zébrées et hover bleu clair

---

## 🔐 Connexion

| Rôle | Droits |
|------|--------|
| **Admin** | CRUD complet (ajouter, modifier, supprimer) |
| **Utilisateur** | Lecture seule (consulter, statistiques) |

Identifiant et mot de passe : n'importe quoi (ex: `admin` / `1234`)

---

## 📁 Structure

```
HRManagerPro/
├── src/
│   ├── Main.java              → Point d'entrée
│   ├── Theme.java             → Couleurs, fonts, composants stylisés
│   ├── UIComponents.java      → RoundedPanel, PremiumButton, KpiCard, Charts...
│   ├── DataStore.java         → Modèles + données + store singleton
│   ├── LoginFrame.java        → Écran d'authentification
│   ├── MainFrame.java         → Fenêtre principale + sidebar
│   ├── DashboardAndEmployees.java → Pages 1 et 2
│   └── AllPanels.java         → Pages 3, 4, 5, 6, 7
├── build_and_run.bat          → Compiler + lancer (Windows)
├── build_and_run.sh           → Compiler + lancer (Linux/Mac)
└── README.md
```
