import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PreemptPriority {

    public static class Task {
        public final int pid;
        public final int arrivalTime;
        public final int burstTime;
        public final int priority; 

        public int remainingBurst;
        public int firstDispatchTime = -1;
        public int completionTime = 0;
        public int turnaroundTime = 0;
        public int waitingTime = 0;
        public int responseTime = 0;
        public boolean finished = false;

        public Task(int pid, int arrivalTime, int burstTime, int priority) {
            this.pid = pid;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.priority = priority;
            this.remainingBurst = burstTime;
        }
    }

    public static class TimelineSlice {
        public final String label;
        public final int startTick;
        public int endTick;

        public TimelineSlice(String label, int startTick, int endTick) {
            this.label = label;
            this.startTick = startTick;
            this.endTick = endTick;
        }
    }

    public static class SimulationSummary {
        public final List<Task> tasks;
        public final List<TimelineSlice> ganttChart;
        public final double avgWaitingTime;
        public final double avgTurnaroundTime;
        public final double avgResponseTime;
        public final double cpuUtilization;
        public final double throughput;
        public final int totalElapsedTime;

        public SimulationSummary(
                List<Task> tasks,
                List<TimelineSlice> ganttChart,
                double avgWaitingTime,
                double avgTurnaroundTime,
                double avgResponseTime,
                double cpuUtilization,
                double throughput,
                int totalElapsedTime) {
            this.tasks = tasks;
            this.ganttChart = ganttChart;
            this.avgWaitingTime = avgWaitingTime;
            this.avgTurnaroundTime = avgTurnaroundTime;
            this.avgResponseTime = avgResponseTime;
            this.cpuUtilization = cpuUtilization;
            this.throughput = throughput;
            this.totalElapsedTime = totalElapsedTime;
        }
    }

    public static SimulationSummary simulatePreemptivePriority(List<Task> inputTasks) {
        if (inputTasks == null) {
            throw new IllegalArgumentException("Task list cannot be null.");
        }

        List<TimelineSlice> ganttChart = new ArrayList<>();
        if (inputTasks.isEmpty()) {
            return new SimulationSummary(inputTasks, ganttChart, 0, 0, 0, 0, 0, 0);
        }

        for (Task t : inputTasks) {
            if (t == null) {
                throw new IllegalArgumentException("Task list cannot contain null entries.");
            }
            t.remainingBurst = t.burstTime;
            t.firstDispatchTime = -1;
            t.completionTime = 0;
            t.turnaroundTime = 0;
            t.waitingTime = 0;
            t.responseTime = 0;
            t.finished = false;
        }

        int currentTick = 0;
        int completedTasks = 0;
        int totalBurstTime = 0;
        int n = inputTasks.size();

        while (completedTasks < n) {
            Task selected = null;

            for (Task candidate : inputTasks) {
                if (!candidate.finished && candidate.arrivalTime <= currentTick) {
                    if (selected == null
                            || candidate.priority < selected.priority
                            || (candidate.priority == selected.priority
                                    && candidate.arrivalTime < selected.arrivalTime)
                            || (candidate.priority == selected.priority
                                    && candidate.arrivalTime == selected.arrivalTime
                                    && candidate.pid < selected.pid)) {
                        selected = candidate;
                    }
                }
            }

            if (selected == null) {
                appendOrExtendGantt(ganttChart, "IDLE", currentTick, currentTick + 1);
                currentTick++;
            } else {
                if (selected.firstDispatchTime == -1) {
                    selected.firstDispatchTime = currentTick;
                }

                appendOrExtendGantt(ganttChart, "P" + selected.pid, currentTick, currentTick + 1);
                selected.remainingBurst--;
                totalBurstTime++;
                currentTick++;

                if (selected.remainingBurst == 0) {
                    selected.completionTime = currentTick;
                    selected.turnaroundTime = selected.completionTime - selected.arrivalTime;
                    selected.waitingTime = selected.turnaroundTime - selected.burstTime;
                    selected.responseTime = selected.firstDispatchTime - selected.arrivalTime;
                    selected.finished = true;
                    completedTasks++;
                }
            }
        }

        double sumWT = 0;
        double sumTAT = 0;
        double sumRT = 0;

        for (Task t : inputTasks) {
            sumWT += t.waitingTime;
            sumTAT += t.turnaroundTime;
            sumRT += t.responseTime;
        }

        int totalElapsed = currentTick;
        double avgWT = sumWT / n;
        double avgTAT = sumTAT / n;
        double avgRT = sumRT / n;
        double cpuUtilization = ((double) totalBurstTime / totalElapsed) * 100.0;
        double throughput = (double) n / totalElapsed;

        return new SimulationSummary(
                inputTasks, ganttChart, avgWT, avgTAT, avgRT, cpuUtilization, throughput, totalElapsed);
    }

    // Helper method to merge consecutive identical ticks into a single Gantt segment
    private static void appendOrExtendGantt(List<TimelineSlice> gantt, String label, int start, int end) {
        if (!gantt.isEmpty() && gantt.get(gantt.size() - 1).label.equals(label)) {
            gantt.get(gantt.size() - 1).endTick = end;
        } else {
            gantt.add(new TimelineSlice(label, start, end));
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== PRE-EMPTIVE PRIORITY CPU SCHEDULING SIMULATOR ===");
        System.out.println("(Convention: Lower priority integer = Higher priority)\n");

        System.out.print("Enter number of processes: ");
        int n = sc.nextInt();

        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            System.out.println("\n--- Process " + (i + 1) + " ---");
            System.out.print("Process ID (numeric, e.g., 1 for P1): ");
            int pid = sc.nextInt();
            System.out.print("Arrival Time: ");
            int at = sc.nextInt();
            System.out.print("Burst Time: ");
            int bt = sc.nextInt();
            System.out.print("Priority: ");
            int prio = sc.nextInt();

            tasks.add(new Task(pid, at, bt, prio));
        }

        SimulationSummary result = simulatePreemptivePriority(tasks);

        System.out.println("\n======================================================================");
        System.out.println("GANTT CHART (Time-Scaled)");
        System.out.println("======================================================================");
        StringBuilder topBorder = new StringBuilder();
        StringBuilder labelRow = new StringBuilder();
        StringBuilder timeRow = new StringBuilder();

        if (!result.ganttChart.isEmpty()) {
            timeRow.append(result.ganttChart.get(0).startTick);
            for (TimelineSlice slice : result.ganttChart) {
                int duration = slice.endTick - slice.startTick;
                int width = Math.max(slice.label.length() + 2, duration * 3);

                topBorder.append("+").append("-".repeat(width));
                int leftPad = (width - slice.label.length()) / 2;
                int rightPad = width - slice.label.length() - leftPad;
                labelRow.append("|").append(" ".repeat(leftPad)).append(slice.label).append(" ".repeat(rightPad));

                String endStr = String.valueOf(slice.endTick);
                timeRow.append(String.format("%" + (width + 1) + "s", endStr));
            }
            System.out.println(topBorder + "+");
            System.out.println(labelRow + "|");
            System.out.println(topBorder + "+");
            System.out.println(timeRow);
        }

        System.out.println("\n=======================================================================================");
        System.out.printf("%-6s %-9s %-7s %-10s %-12s %-12s %-9s %-9s%n",
                "PID", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response");
        System.out.println("---------------------------------------------------------------------------------------");
        for (Task t : result.tasks) {
            System.out.printf("P%-5d %-9d %-7d %-10d %-12d %-12d %-9d %-9d%n",
                    t.pid, t.arrivalTime, t.burstTime, t.priority,
                    t.completionTime, t.turnaroundTime, t.waitingTime, t.responseTime);
        }
        System.out.println("=======================================================================================");

        System.out.println("\nSYSTEM PERFORMANCE SUMMARY:");
        System.out.printf("• Average Waiting Time    : %.2f time units%n", result.avgWaitingTime);
        System.out.printf("• Average Turnaround Time : %.2f time units%n", result.avgTurnaroundTime);
        System.out.printf("• Average Response Time   : %.2f time units%n", result.avgResponseTime);
        System.out.printf("• CPU Utilization         : %.2f%%%n", result.cpuUtilization);
        System.out.printf("• Throughput              : %.4f processes/time unit%n", result.throughput);

        sc.close();
    }
}