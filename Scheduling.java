import java.util.*;

/**
 * ICS26012 - Operating Systems | Group 10
 * Authors: ABUDA, AQUINO, AURELIO, CIAR, REYES | 3ITE
 *  - Priority (Preemptive): PreemptPriority_AQUINO.java
 *  - SJF (Non-preemptive):  SJFAlgo_CIAR.java
 *  - C-SCAN:                CSCAN_ABUDA.java
 *  - C-LOOK:                clook_AURELIO.java
 *  - FCFS:                  FCFSDiskScheduler_REYESjava
 */
public final class Scheduling {

    public enum Algorithm {
        PRIORITY("Priority (Preemptive)", true),
        SJF("Shortest Job First (Non-preemptive)", true),
        CLOOK("C-LOOK", false),
        CSCAN("C-SCAN", false),
        FCFS("FCFS", false);

        public final String title;
        public final boolean cpu;

        Algorithm(String title, boolean cpu) {
            this.title = title;
            this.cpu = cpu;
        }
    }

    public static class Process {
        public final String pid;
        public final int arrival, burst, priority;

        public Process(String pid, int arrival, int burst, int priority) {
            this.pid = pid;
            this.arrival = arrival;
            this.burst = burst;
            this.priority = priority;
        }
    }

    public static class Segment {
        public final int process, start;
        public int end;

        Segment(int process, int start, int end) {
            this.process = process;
            this.start = start;
            this.end = end;
        }
    }

    public static class CpuResult {
        public final List<Process> processes;
        public final List<Segment> segments = new ArrayList<>();
        public final int[] completion, first;
        public int elapsed, busy;

        CpuResult(List<Process> p) {
            processes = p;
            completion = new int[p.size()];
            first = new int[p.size()];
            Arrays.fill(first, -1);
        }

        public int tat(int i) { return completion[i] - processes.get(i).arrival; }
        public int wt(int i)  { return tat(i) - processes.get(i).burst; }
        public int rt(int i)  { return first[i] - processes.get(i).arrival; }

        public double avg(int metric) {
            long sum = 0;
            for (int i = 0; i < processes.size(); i++)
                sum += metric == 0 ? tat(i) : metric == 1 ? wt(i) : rt(i);
            return (double) sum / processes.size();
        }

        public double utilization() { return elapsed == 0 ? 0 : 100.0 * busy / elapsed; }
        public double throughput()  { return elapsed == 0 ? 0 : (double) processes.size() / elapsed; }

        void add(int i, int start, int end) {
            if (end <= start) return;
            if (!segments.isEmpty()) {
                Segment last = segments.get(segments.size() - 1);
                if (last.process == i && last.end == start) {
                    last.end = end;
                    return;
                }
            }
            segments.add(new Segment(i, start, end));
        }
    }

    // =========================================================================
    // CPU SCHEDULING DISPATCHER
    // =========================================================================
    public static CpuResult cpu(Algorithm a, List<Process> input) {
        if (!a.cpu || input == null || input.isEmpty())
            throw new IllegalArgumentException("CPU algorithm and processes required.");

        List<Process> pList = new ArrayList<>(input);
        CpuResult r = new CpuResult(pList);
        for (Process x : pList) {
            if (x.arrival < 0 || x.burst <= 0 || x.priority < 0)
                throw new IllegalArgumentException("Invalid process values.");
            r.busy += x.burst;
        }

        if (a == Algorithm.SJF) {
            ArrayList<SJFAlgo_CIAR.Process> sjfInput = new ArrayList<>();
            for (int i = 0; i < pList.size(); i++) {
                Process p = pList.get(i);
                sjfInput.add(new SJFAlgo_CIAR.Process(i + 1, p.arrival, p.burst));
            }
            SJFAlgo_CIAR.Result sjfRes = SJFAlgo_CIAR.runSJF(sjfInput);

            for (int i = 0; i < sjfRes.processes.size(); i++) {
                SJFAlgo_CIAR.Process sp = sjfRes.processes.get(i);
                r.completion[i] = sp.ct;
                r.first[i] = sp.arrival + sp.rt;
            }
            for (SJFAlgo_CIAR.Segment seg : sjfRes.gantt) {
                int idx = seg.name.equals("IDLE") ? -1 : Integer.parseInt(seg.name.substring(1)) - 1;
                r.add(idx, seg.start, seg.end);
            }
            r.elapsed = sjfRes.totalTime;
            return r;

        } else {
            List<PreemptPriority_AQUINO.Task> tasks = new ArrayList<>();
            for (int i = 0; i < pList.size(); i++) {
                Process p = pList.get(i);
                tasks.add(new PreemptPriority_AQUINO.Task(i + 1, p.arrival, p.burst, p.priority));
            }
            PreemptPriority_AQUINO.SimulationSummary prioRes = PreemptPriority_AQUINO.simulatePreemptivePriority(tasks);

            for (int i = 0; i < prioRes.tasks.size(); i++) {
                PreemptPriority_AQUINO.Task t = prioRes.tasks.get(i);
                r.completion[i] = t.completionTime;
                r.first[i] = t.firstDispatchTime;
            }
            for (PreemptPriority_AQUINO.TimelineSlice slice : prioRes.ganttChart) {
                int idx = slice.label.equals("IDLE") ? -1 : Integer.parseInt(slice.label.substring(1)) - 1;
                r.add(idx, slice.startTick, slice.endTick);
            }
            r.elapsed = prioRes.totalElapsedTime;
            return r;
        }
    }

    public static class Step {
        public final int from, to;
        public final String type;
        public final boolean service, wrap;

        Step(int from, int to, String type, boolean service, boolean wrap) {
            this.from = from;
            this.to = to;
            this.type = type;
            this.service = service;
            this.wrap = wrap;
        }

        public int distance() { return Math.abs(to - from); }
    }

    public static class DiskResult {
        public final int head, size;
        public final List<Step> steps = new ArrayList<>();
        public final List<Integer> order = new ArrayList<>();
        public long total;

        DiskResult(int head, int size) {
            this.head = head;
            this.size = size;
        }

        void move(int target, String type, boolean service, boolean wrap) {
            int from = steps.isEmpty() ? head : steps.get(steps.size() - 1).to;
            Step s = new Step(from, target, type, service, wrap);
            steps.add(s);
            total += s.distance();
            if (service) order.add(target);
        }

        public double average() {
            return order.isEmpty() ? 0 : (double) total / order.size();
        }
    }

    // =========================================================================
    // DISK SCHEDULING DISPATCHER 
    // =========================================================================
    public static DiskResult disk(Algorithm a, List<Integer> queue, int head, int size, boolean up) {
        if (a.cpu || queue == null || queue.isEmpty() || size < 2 || head < 0 || head >= size)
            throw new IllegalArgumentException("Invalid disk configuration.");

        for (int v : queue) {
            if (v < 0 || v >= size)
                throw new IllegalArgumentException("Cylinder " + v + " is out of range (0 to " + (size - 1) + ").");
        }

        DiskResult r = new DiskResult(head, size);

        if (a == Algorithm.FCFS) {
            FCFSDiskScheduleResult_REYES fcfs = new FCFSDiskScheduler_REYES().schedule(head, queue, size);
            List<Integer> path = fcfs.getSeekPath();
            for (int i = 0; i < fcfs.getServiceOrder().size(); i++) {
                r.move(path.get(i + 1), "Service", true, false);
            }
            return r;

        } else if (a == Algorithm.CSCAN) {
            DiskScheduler_ABUDA.Direction dir = up
                    ? DiskScheduler_ABUDA.Direction.RIGHT
                    : DiskScheduler_ABUDA.Direction.LEFT;
            DiskScheduleResult_ABUDA cscanRes = new CSCAN_ABUDA().schedule(queue, head, size, dir);

            List<Integer> seq = cscanRes.getSeekSequence();
            int boundary = up ? size - 1 : 0;
            int wrapTarget = up ? 0 : size - 1;

            Map<Integer, Integer> remaining = new HashMap<>();
            for (int q : queue) remaining.put(q, remaining.getOrDefault(q, 0) + 1);

            for (int i = 1; i < seq.size(); i++) {
                int from = seq.get(i - 1);
                int to = seq.get(i);
                boolean isWrapJump = (from == boundary && to == wrapTarget);

                if (isWrapJump) {
                    r.move(to, "Wrap", false, true);
                } else if (to == boundary && remaining.getOrDefault(to, 0) == 0) {
                    r.move(to, "Boundary", false, false);
                } else {
                    r.move(to, "Service", true, false);
                    remaining.put(to, Math.max(0, remaining.getOrDefault(to, 0) - 1));
                }
            }
            return r;

        } else {
            ArrayList<Integer> reqCopy = new ArrayList<>(queue);
            ArrayList<Integer> seq = CLook_AURELIO.schedule(reqCopy, head, up ? "UP" : "DOWN");

            for (int i = 1; i < seq.size(); i++) {
                int from = seq.get(i - 1);
                int to = seq.get(i);
                boolean isWrap = up ? (to < from) : (to > from);
                r.move(to, isWrap ? "Wrap + service" : "Service", true, isWrap);
            }
            return r;
        }
    }
}