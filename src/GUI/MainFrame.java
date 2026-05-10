package GUI;

import java.util.ArrayList;
import java.util.HashSet;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.Font;
import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import Model.Process;
import Model.Process_Queue;

import Scheduler.SRTFScheduler;
import Scheduler.RoundRobin;

import Metrics.MetricsCalculator;

public class MainFrame extends JFrame {
    
    private boolean darkMode = false;

    private JPanel mainPanel;

    private JTextArea outputArea;

    private JTable processTable;

    private JPanel ganttContainer;

    public MainFrame() {

        // ================= WINDOW =================

        setTitle("CPU Scheduling Simulator");

        setSize(1000, 860);

        setLocationRelativeTo(null);

        setMinimumSize(
                new Dimension(1000, 860));

        setResizable(true);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ================= MAIN PANEL =================

        mainPanel = new JPanel();

        mainPanel.setLayout(null);

        mainPanel.setBackground(
                new Color(245, 247, 250));

        add(mainPanel, BorderLayout.CENTER);

        // ================= LABELS =================

        JLabel lblProcesses =
                new JLabel("Number of Processes:");

        lblProcesses.setBounds(20, 15, 250, 30);

        lblProcesses.setFont(
                new Font("Arial", Font.BOLD, 20));

        mainPanel.add(lblProcesses);

        JTextField txtProcesses =
                new JTextField();

        txtProcesses.setBounds(260, 13, 140, 38);

        txtProcesses.setFont(
                new Font("Arial", Font.PLAIN, 18));

        mainPanel.add(txtProcesses);

        JLabel lblQuantum =
                new JLabel("Quantum:");

        lblQuantum.setBounds(470, 15, 140, 30);

        lblQuantum.setFont(
                new Font("Arial", Font.BOLD, 20));

        mainPanel.add(lblQuantum);

        JTextField txtQuantum =
                new JTextField();

        txtQuantum.setBounds(590, 13, 140, 38);

        txtQuantum.setFont(
                new Font("Arial", Font.PLAIN, 18));

        mainPanel.add(txtQuantum);

        // ================= TABLE =================

        String[] columns =
                {"PID", "Arrival", "Burst"};

        DefaultTableModel model =
                new DefaultTableModel(columns, 0);

        JTable processTable =
                new JTable(model);

        processTable.setRowHeight(32);

        processTable.setFont(
                new Font("Arial", Font.PLAIN, 17));

        processTable.setGridColor(
                new Color(220, 220, 220));

        processTable.setSelectionBackground(
                new Color(52, 152, 219));

        processTable.setSelectionForeground(
                Color.WHITE);

        processTable.setShowVerticalLines(false);

        processTable.setShowHorizontalLines(true);

        processTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 17));

        processTable.getTableHeader().setBackground(
                new Color(44, 62, 80));

        processTable.getTableHeader().setForeground(
                Color.WHITE);

        processTable.getTableHeader()
                .setReorderingAllowed(false);

        JScrollPane tableScroll =
                new JScrollPane(processTable);

        tableScroll.setBounds(20, 85, 690, 240);

        mainPanel.add(tableScroll);

        // ================= BUTTONS =================

        JButton btnAdd =
                createButton(
                        "Add Process",
                        new Color(46, 204, 113));

        JButton btnDelete =
                createButton(
                        "Delete Row",
                        new Color(231, 76, 60));

        JButton btnSJF =
                createButton(
                        "Run SJF",
                        new Color(52, 152, 219));

        JButton btnRR =
                createButton(
                        "Run RR",
                        new Color(155, 89, 182));

        mainPanel.add(btnAdd);

        mainPanel.add(btnDelete);

        mainPanel.add(btnSJF);

        mainPanel.add(btnRR);

        // ================= BUTTON ACTIONS =================

        btnAdd.addActionListener(e -> {

            model.addRow(new Object[]{"", "", ""});

        });

        btnDelete.addActionListener(e -> {

            int selectedRow =
                    processTable.getSelectedRow();

            if (selectedRow != -1) {

                model.removeRow(selectedRow);

            } else {

                JOptionPane.showMessageDialog(this,
                        "Select a row first");
            }
        });

        // ================= OUTPUT AREA =================

        JTextArea outputArea =
                new JTextArea();

        outputArea.setEditable(false);

        outputArea.setLineWrap(true);

        outputArea.setWrapStyleWord(true);

        outputArea.setBackground(Color.WHITE);

        outputArea.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 10, 10, 10));

        outputArea.setFont(
                new Font("Monospaced",
                        Font.PLAIN,
                        17));

        JScrollPane outputScroll =
                new JScrollPane(outputArea);

        outputScroll.setBounds(
                20, 350, 920, 270);

        mainPanel.add(outputScroll);

        // ================= GANTT CONTAINER =================

        ganttContainer = new JPanel();

        ganttContainer.setLayout(
                new FlowLayout(
                        FlowLayout.CENTER,
                        10,
                        10));

        ganttContainer.setBounds(
                20, 640, 920, 130);

        ganttContainer.setBackground(
                Color.WHITE);

        mainPanel.add(ganttContainer);

        // ================= RESPONSIVE =================

        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {

                int width = getWidth();

                int tableWidth =
                        width - 340;

                int buttonX =
                        width - 250;

                // ================= TABLE =================

                tableScroll.setBounds(
                        20,
                        85,
                        tableWidth,
                        240);

                // ================= BUTTONS =================

                btnAdd.setBounds(
                        buttonX,
                        90,
                        180,
                        45);

                btnDelete.setBounds(
                        buttonX,
                        150,
                        180,
                        45);

                btnSJF.setBounds(
                        buttonX,
                        230,
                        180,
                        45);

                btnRR.setBounds(
                        buttonX,
                        290,
                        180,
                        45);

                // ================= OUTPUT =================

                outputScroll.setBounds(
                        20,
                        350,
                        width - 60,
                        270);

                // ================= GANTT =================

                ganttContainer.setBounds(
                        20,
                        640,
                        width - 60,
                        130);
            }
        });

        // ================= SJF =================

        btnSJF.addActionListener(e -> {

            if (validateInput(model, txtQuantum)) {

                ArrayList<Process> processes =
                        readProcesses(model);

                Process_Queue queue =
                        new Process_Queue();

                for (Process p : processes) {

                    queue.addProcess(p);
                }

                SRTFScheduler scheduler =
                        new SRTFScheduler(queue);

                scheduler.run();

                GanttChartPanel chartPanel =
                        new GanttChartPanel(
                                scheduler.getGanttData(),
                                "SRTF");

                JScrollPane chartScroll =
                        new JScrollPane(
                                chartPanel,
                                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

                ganttContainer.removeAll();

                ganttContainer.add(chartScroll);

                ganttContainer.revalidate();

                ganttContainer.repaint();

                MetricsCalculator.calculate(processes);

                String result =
                        "===== SJF (SRTF) RESULTS =====\n\n";

                for (Process p : processes) {

                    result +=
                            "P" + p.getId()
                            + " | WT = "
                            + p.getWaitingTime()
                            + " | TAT = "
                            + p.getTurnaroundTime()
                            + " | RT = "
                            + p.getResponseTime()
                            + "\n";
                }

                result += "\nAverage WT = "
                        + String.format("%.2f",
                        MetricsCalculator.averageWT(processes));

                result += "\nAverage TAT = "
                        + String.format("%.2f",
                        MetricsCalculator.averageTAT(processes));

                result += "\nAverage RT = "
                        + String.format("%.2f",
                        MetricsCalculator.averageRT(processes));

                result += "\n\nTimeline:\n";

                result += scheduler.getExecutionTimeline();

                outputArea.setText(result);
            }

        });

        // ================= RR =================

        btnRR.addActionListener(e -> {

            if (validateInput(model, txtQuantum)) {

                ArrayList<Process> processes =
                        readProcesses(model);

                int quantum =
                        Integer.parseInt(
                                txtQuantum.getText().trim());

                RoundRobin.run(processes, quantum);

                GanttChartPanel rrChart =
                        new GanttChartPanel(
                                RoundRobin.getGanttData(),
                                "Round Robin");

                JScrollPane chartScroll =
                        new JScrollPane(
                                rrChart,
                                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

                ganttContainer.removeAll();

                ganttContainer.add(chartScroll);

                ganttContainer.revalidate();

                ganttContainer.repaint();

                MetricsCalculator.calculate(processes);

                String result =
                        "===== ROUND ROBIN RESULTS =====\n\n";

                for (Process p : processes) {

                    result +=
                            "P" + p.getId()
                            + " | WT = "
                            + p.getWaitingTime()
                            + " | TAT = "
                            + p.getTurnaroundTime()
                            + " | RT = "
                            + p.getResponseTime()
                            + "\n";
                }

                result += "\nAverage WT = "
                        + String.format("%.2f",
                        MetricsCalculator.averageWT(processes));

                result += "\nAverage TAT = "
                        + String.format("%.2f",
                        MetricsCalculator.averageTAT(processes));

                result += "\nAverage RT = "
                        + String.format("%.2f",
                        MetricsCalculator.averageRT(processes));

                outputArea.setText(result);
            }

        });

        setVisible(true);
    }

    // ================= CREATE BUTTON =================

    private JButton createButton(
            String text,
            Color color) {

        JButton button =
                new JButton(text);

        button.setFont(
                new Font("Arial",
                        Font.BOLD,
                        17));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        return button;
    }

    // ================= VALIDATION =================

    private boolean validateInput(
            DefaultTableModel model,
            JTextField txtQuantum) {

        HashSet<String> ids =
                new HashSet<>();

        String quantumText =
                txtQuantum.getText().trim();

        if (quantumText.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Quantum field is empty");

            return false;
        }

        try {

            int quantum =
                    Integer.parseInt(quantumText);

            if (quantum <= 0) {

                JOptionPane.showMessageDialog(this,
                        "Quantum must be greater than 0");

                return false;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Quantum must be a number");

            return false;
        }

        for (int i = 0;
             i < model.getRowCount();
             i++) {

            Object pidObj =
                    model.getValueAt(i, 0);

            Object arrivalObj =
                    model.getValueAt(i, 1);

            Object burstObj =
                    model.getValueAt(i, 2);

            String pidText =
                    pidObj == null
                    ? ""
                    : pidObj.toString().trim();

            String arrivalText =
                    arrivalObj == null
                    ? ""
                    : arrivalObj.toString().trim();

            String burstText =
                    burstObj == null
                    ? ""
                    : burstObj.toString().trim();

            boolean allEmpty =
                    pidText.isEmpty()
                    && arrivalText.isEmpty()
                    && burstText.isEmpty();

            boolean someEmpty =
                    pidText.isEmpty()
                    || arrivalText.isEmpty()
                    || burstText.isEmpty();

            if (allEmpty) {

                continue;
            }

            if (someEmpty) {

                JOptionPane.showMessageDialog(this,
                        "All fields must be filled");

                return false;
            }

            if (ids.contains(pidText)) {

                JOptionPane.showMessageDialog(this,
                        "Duplicate PID found");

                return false;
            }

            ids.add(pidText);

            try {

                int pid =
                        Integer.parseInt(pidText);

                int arrival =
                        Integer.parseInt(arrivalText);

                int burst =
                        Integer.parseInt(burstText);

                if (pid < 0) {

                    JOptionPane.showMessageDialog(this,
                            "PID cannot be negative");

                    return false;
                }

                if (arrival < 0) {

                    JOptionPane.showMessageDialog(this,
                            "Arrival Time cannot be negative");

                    return false;
                }

                if (burst <= 0) {

                    JOptionPane.showMessageDialog(this,
                            "Burst Time must be greater than 0");

                    return false;
                }

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(this,
                        "PID, Arrival and Burst must be numbers");

                return false;
            }
        }

        return true;
    }

    // ================= READ PROCESSES =================

    private ArrayList<Process> readProcesses(
            DefaultTableModel model) {

        ArrayList<Process> processes =
                new ArrayList<>();

        for (int i = 0;
             i < model.getRowCount();
             i++) {

            Object pidObj =
                    model.getValueAt(i, 0);

            Object arrivalObj =
                    model.getValueAt(i, 1);

            Object burstObj =
                    model.getValueAt(i, 2);

            String pidText =
                    pidObj == null
                    ? ""
                    : pidObj.toString().trim();

            String arrivalText =
                    arrivalObj == null
                    ? ""
                    : arrivalObj.toString().trim();

            String burstText =
                    burstObj == null
                    ? ""
                    : burstObj.toString().trim();

            if (pidText.isEmpty()
                    && arrivalText.isEmpty()
                    && burstText.isEmpty()) {

                continue;
            }

            int pid =
                    Integer.parseInt(pidText);

            int arrival =
                    Integer.parseInt(arrivalText);

            int burst =
                    Integer.parseInt(burstText);

            Process p =
                    new Process(pid,
                            arrival,
                            burst);

            processes.add(p);
        }

        return processes;
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new MainFrame();

        });

    }
}