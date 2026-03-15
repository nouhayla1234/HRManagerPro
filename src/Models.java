import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// ══════════════════════════════════════
//  Employee
// ══════════════════════════════════════
class Employee {
    public enum Type { PERMANENT, CONTRACTUEL, MANAGER, STAGIAIRE }

    public int    id;
    public String prenom, nom, dept, email, date;
    public Type   type;
    public double salaire, bonus, taux, heures, prime;

    public Employee(int id, String prenom, String nom, Type type, String dept,
                    double salaire, double bonus, double taux, double heures,
                    double prime, String date, String email) {
        this.id = id; this.prenom = prenom; this.nom = nom;
        this.type = type; this.dept = dept;
        this.salaire = salaire; this.bonus = bonus;
        this.taux = taux; this.heures = heures; this.prime = prime;
        this.date = date; this.email = email;
    }

    public String fullName() { return prenom + " " + nom; }

    public double salaireMensuel() {
        if (type == Type.CONTRACTUEL) return taux * heures;
        if (type == Type.MANAGER)     return salaire + bonus + prime * 3;
        return salaire + bonus;
    }

    public String typeLabel() {
        if (type == Type.PERMANENT)   return "Permanent";
        if (type == Type.CONTRACTUEL) return "Contractuel";
        if (type == Type.MANAGER)     return "Manager";
        return "Stagiaire";
    }

    public String toString() { return fullName(); }
}

// ══════════════════════════════════════
//  LogEntry
// ══════════════════════════════════════
class LogEntry {
    public enum Action { AJOUT, MODIFICATION, SUPPRESSION, SIMULATION }
    public String date, empName, detail, before, after;
    public Action action;

    public LogEntry(Action action, String empName, String detail, String before, String after) {
        this.action = action; this.empName = empName;
        this.detail = detail; this.before = before; this.after = after;
        this.date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}

// ══════════════════════════════════════
//  AlertEntry
// ══════════════════════════════════════
class AlertEntry {
    public enum Kind { INFO, SUCCESS, DANGER, WARN }
    public Kind kind;
    public String title, desc, time;

    public AlertEntry(Kind kind, String title, String desc) {
        this.kind = kind; this.title = title; this.desc = desc;
        this.time = "A l'instant";
    }
}

// ══════════════════════════════════════
//  DataStore (singleton)
// ══════════════════════════════════════
class DataStore {
    private static DataStore instance;

    public static DataStore get() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    public List<Employee>   employees = new ArrayList<Employee>();
    public List<LogEntry>   logs      = new ArrayList<LogEntry>();
    public List<AlertEntry> alerts    = new ArrayList<AlertEntry>();
    public String currentUserName = "Admin";
    public String currentUserRole = "admin";
    private int nextId = 8;
    public static final double SALARY_THRESHOLD = 25000.0;

    private DataStore() { seed(); }

    private void seed() {
        employees.add(new Employee(1,"Karim","Benali",     Employee.Type.MANAGER,     "Ingenierie", 22000,3000,0,0,500,  "2021-03-15","k.benali@hrpro.ma"));
        employees.add(new Employee(2,"Nadia","Farouk",     Employee.Type.PERMANENT,   "Finance",    15000,2000,0,0,0,    "2020-07-01","n.farouk@hrpro.ma"));
        employees.add(new Employee(3,"Youssef","Saidani",  Employee.Type.CONTRACTUEL, "Marketing",  0,    0,  95,160,0,  "2023-01-10","y.saidani@hrpro.ma"));
        employees.add(new Employee(4,"Sara","Moukrim",     Employee.Type.STAGIAIRE,   "RH",         3500, 0,  0, 0,  0,  "2024-09-01","s.moukrim@hrpro.ma"));
        employees.add(new Employee(5,"Hamid","Laaroussi",  Employee.Type.PERMANENT,   "Ventes",     18000,4500,0,0,0,    "2019-05-20","h.laaroussi@hrpro.ma"));
        employees.add(new Employee(6,"Amine","Tazi",       Employee.Type.MANAGER,     "Ventes",     24000,2500,0,0,800,  "2018-11-11","a.tazi@hrpro.ma"));
        employees.add(new Employee(7,"Loubna","Hajji",     Employee.Type.CONTRACTUEL, "Ingenierie", 0,    0,  120,140,0, "2024-02-14","l.hajji@hrpro.ma"));

        logs.add(new LogEntry(LogEntry.Action.MODIFICATION,"Karim Benali",  "Salaire modifie","20000 MAD","22000 MAD"));
        logs.add(new LogEntry(LogEntry.Action.AJOUT,       "Sara Moukrim",  "Nouvel employe ajoute","-","Stagiaire RH"));
        logs.add(new LogEntry(LogEntry.Action.MODIFICATION,"Amine Tazi",    "Promotion Manager","Senior","Manager"));

        alerts.add(new AlertEntry(AlertEntry.Kind.WARN,   "Seuil budgetaire approche","Budget Ingenierie > 80% du plafond."));
        alerts.add(new AlertEntry(AlertEntry.Kind.INFO,   "2 contrats expirent","Youssef Saidani et Loubna Hajji."));
        alerts.add(new AlertEntry(AlertEntry.Kind.DANGER, "Salaire hors plafond","Amine Tazi depasse 25 000 MAD/mois."));
    }

    public int nextId() { return nextId++; }

    public double totalBudget() {
        double sum = 0;
        for (Employee e : employees) sum += e.salaireMensuel();
        return sum;
    }

    public double avgSalary() {
        if (employees.isEmpty()) return 0;
        return totalBudget() / employees.size();
    }

    public Employee topEarner() {
        Employee top = null;
        for (Employee e : employees) {
            if (top == null || e.salaireMensuel() > top.salaireMensuel()) top = e;
        }
        return top;
    }

    public double budgetForDept(String dept) {
        double sum = 0;
        for (Employee e : employees) if (e.dept.equals(dept)) sum += e.salaireMensuel();
        return sum;
    }

    public int countByType(Employee.Type t) {
        int n = 0;
        for (Employee e : employees) if (e.type == t) n++;
        return n;
    }

    public double avgByType(Employee.Type t) {
        double sum = 0; int n = 0;
        for (Employee e : employees) if (e.type == t) { sum += e.salaireMensuel(); n++; }
        return n == 0 ? 0 : sum / n;
    }

    public void addLog(LogEntry.Action a, String emp, String detail, String before, String after) {
        logs.add(0, new LogEntry(a, emp, detail, before, after));
    }

    public void addAlert(AlertEntry.Kind k, String title, String desc) {
        alerts.add(0, new AlertEntry(k, title, desc));
    }
}
