package Scheduler;

import Model.Process;
import Model.GanttEntry;

import java.util.*;

public class RoundRobin {

    // ================= GANTT DATA =================

    private static List<GanttEntry> ganttData =
            new ArrayList<>();

    public static void run(List<Process> processes,
                           int quantum) {

        ganttData.clear();

        Queue<Process> queue =
                new LinkedList<>();

        int currentTime = 0;

        List<Integer> timeline =
                new ArrayList<>();

        processes.sort(
                Comparator.comparingInt(
                        Process::getArrivalTime));

        int i = 0;

        queue.add(processes.get(0));

        i++;

        while (!queue.isEmpty()) {

            Process current =
                    queue.poll();

            // أول مرة يدخل CPU
            if (!current.isStarted()) {

                current.setStarted(true);

                current.setResponseTime(
                        currentTime
                        - current.getArrivalTime());
            }

            int startTime =
                    currentTime;

            // لو محتاج وقت أكبر من quantum
            if (current.getRemainingTime() > quantum) {

                currentTime += quantum;

                current.setRemainingTime(
                        current.getRemainingTime()
                                - quantum);

                timeline.add(current.getId());

                // ================= GANTT =================

                ganttData.add(
                        new GanttEntry(
                                "P" + current.getId(),
                                startTime,
                                currentTime));

                // إضافة العمليات الجديدة
                while (i < processes.size()
                        && processes.get(i)
                        .getArrivalTime()
                        <= currentTime) {

                    queue.add(processes.get(i));

                    i++;
                }

                // يرجع للطابور
                queue.add(current);
            }

            // لو هيخلص
            else {

                currentTime +=
                        current.getRemainingTime();

                current.setRemainingTime(0);

                current.setFinishTime(currentTime);

                timeline.add(current.getId());

                // ================= GANTT =================

                ganttData.add(
                        new GanttEntry(
                                "P" + current.getId(),
                                startTime,
                                currentTime));

                // إضافة العمليات الجديدة
                while (i < processes.size()
                        && processes.get(i)
                        .getArrivalTime()
                        <= currentTime) {

                    queue.add(processes.get(i));

                    i++;
                }
            }

            // لو الـ queue فاضية ولسه فيه processes
            if (queue.isEmpty()
                    && i < processes.size()) {

                currentTime =
                        processes.get(i)
                        .getArrivalTime();

                queue.add(processes.get(i));

                i++;
            }
        }

        System.out.println(
                "Timeline: " + timeline);

        for (Process p : processes) {

            System.out.println(
                    "P" + p.getId()
                    + " finished at "
                    + p.getFinishTime()
                    + " | Response Time: "
                    + p.getResponseTime());
        }
    }

    // ================= GET GANTT =================

    public static List<GanttEntry> getGanttData() {

        return ganttData;
    }
}