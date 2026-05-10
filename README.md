[README.md](https://github.com/user-attachments/files/27530795/README.md)
# CPU Scheduling Simulator — Round Robin vs SRTF
### Operating Systems Course | Project C2

---

## What This Project Does

This is a Java desktop application that simulates and compares two CPU scheduling algorithms:

- **Round Robin (RR)** — gives each process a fixed time slice (quantum), rotating fairly through all ready processes
- **SRTF (Shortest Remaining Time First)** — always runs whichever process has the least time left, preempting the current process if a shorter one arrives

You enter your processes (arrival time, burst time) and a time quantum, click Run, and the program shows you:
- A **Gantt chart** for each algorithm (coloured bars showing which process ran at each moment)
- A **metrics table** with Waiting Time, Turnaround Time, and Response Time per process
- A **comparison summary** showing which algorithm performed better
- A **written conclusion** explaining the trade-offs

---

## How to Run

**Requirements:** Java 11 or later (no extra libraries needed)

```bash
# 1. Clone the repository
git clone https://github.com/Seifsaad12/OS-Project.git
cd OS-Project

# 2. Compile everything
javac -d out src/Model/*.java src/Scheduler/*.java src/Metrics/*.java src/View/*.java src/util/*.java src/*.java

# 3. Run
java -cp out Main
```

Or open the project in **IntelliJ IDEA** or **NetBeans** and click Run.

---

## How to Use the Program

1. Enter the **number of processes**
2. For each process enter: **Process ID, Arrival Time, Burst Time**
3. Enter the **Time Quantum** (used by Round Robin)
4. Click **Run**
5. The results appear: Gantt charts, metrics tables, and comparison

### Input Rules
| Field | Rule |
|---|---|
| Arrival Time | Must be ≥ 0 |
| Burst Time | Must be > 0 |
| Process ID | Must be unique |
| Time Quantum | Must be > 0 |

Invalid inputs are rejected with an error message before the simulation starts.

---

## Algorithms Explained

### Round Robin (RR)
Each process gets a fixed **time quantum** (e.g. 2 units). Processes sit in a circular queue — when a process uses up its quantum without finishing, it goes to the back of the queue. This continues until all processes finish.

**Strengths:** Fair, no starvation, good response time for all processes  
**Weakness:** Higher average waiting time if quantum is poorly chosen

### SRTF — Shortest Remaining Time First
At every moment, the CPU picks the ready process with the **shortest remaining burst time**. If a new process arrives with a shorter remaining time than the running one, it immediately takes over (preemption).

**Strengths:** Minimises average waiting time  
**Weakness:** Long processes can starve if short ones keep arriving; requires knowing burst times in advance

---

## Metrics Explained

| Metric | Formula | Meaning |
|---|---|---|
| **Waiting Time (WT)** | TAT − Burst Time | How long the process waited in the ready queue |
| **Turnaround Time (TAT)** | Finish Time − Arrival Time | Total time from arrival to completion |
| **Response Time (RT)** | First CPU time − Arrival Time | How long until the process first got the CPU |

---

## Project Structure

```
OS-Project/
│
├── src/
│   ├── Model/
│   │   ├── Process.java          # Process data class (Person 1)
│   │   ├── Process_Queue.java    # Queue of processes (Person 1)
│   │   └── GanttEntry.java       # One bar in the Gantt chart (Person 1)
│   │
│   ├── Scheduler/
│   │   ├── SRTFScheduler.java    # SRTF logic — preemptive (Person 2 + 3)
│   │   └── RoundRobin.java       # Round Robin logic (Person 4)
│   │
│   ├── Metrics/
│   │   └── MetricsCalculator.java # WT, TAT, RT calculations (Person 5)
│   │
│   ├── View/
│   │   ├── GanttChartPanel.java  # Draws Gantt charts (Person 7)
│   │   └── ComparisonPanel.java  # Comparison table + conclusion (Person 7)
│   │
│   ├── util/
│   │   └── Validation.java       # Input validation (Person 1)
│   │
│   └── MainGUI.java              # Main window and GUI (Person 6)
│
└── README.md                     # This file (Person 7)
```

---

## Team

| Person | Task |
|---|---|
| Person 1 | Process class, input handling, validation |
| Person 2 | SRTF scheduling logic |
| Person 3 | SRTF completion time and Gantt data |
| Person 4 | Round Robin scheduling logic |
| Person 5 | Metrics calculation (WT, TAT, RT) |
| Person 6 | GUI — main window, input screen, layout |
| Person 7 | Gantt chart drawing, comparison panel, README, final report |

---

## Test Scenarios

### Scenario A — Basic Mixed Workload
| PID | Arrival | Burst |
|-----|---------|-------|
| P1  | 0       | 8     |
| P2  | 1       | 4     |
| P3  | 2       | 9     |
| P4  | 3       | 5     |

Quantum = 2

### Scenario B — Quantum Effect (run twice with different quanta)
Same processes as Scenario A, but run with quantum = 1 then quantum = 5 to see how quantum size changes RR results.

### Scenario C — Short-Job-Heavy (shows SRTF advantage)
| PID | Arrival | Burst |
|-----|---------|-------|
| P1  | 0       | 10    |
| P2  | 1       | 2     |
| P3  | 2       | 1     |
| P4  | 3       | 3     |
| P5  | 4       | 1     |

### Scenario D — Fairness Test (shows RR advantage)
All processes arrive at the same time with similar burst times — RR distributes time evenly, SRTF may still favour shorter ones.

### Scenario E — Validation Test
Enter arrival time = −1 → program must show error and refuse to run.

---

*Operating Systems Course — CPU Scheduling Comparison Project (C2: Round Robin vs SRTF)*
