import java.util.*;

/** Pure scheduling algorithms, independent of the GUI. */
public final class Scheduling {
    public enum Algorithm {
        PRIORITY("Priority (Preemptive)", true), SJF("Shortest Job First (Non-preemptive)", true),
        CLOOK("C-LOOK", false), CSCAN("C-SCAN", false), FCFS("FCFS", false);
        public final String title; public final boolean cpu;
        Algorithm(String title, boolean cpu) { this.title=title; this.cpu=cpu; }
    }
    public static class Process {
        public final String pid; public final int arrival, burst, priority;
        public Process(String pid, int arrival, int burst, int priority) {this.pid=pid;this.arrival=arrival;this.burst=burst;this.priority=priority;}
    }
    public static class Segment {
        public final int process,start; public int end;
        Segment(int process,int start,int end){this.process=process;this.start=start;this.end=end;}
    }
    public static class CpuResult {
        public final List<Process> processes; public final List<Segment> segments=new ArrayList<>();
        public final int[] completion,first; public int elapsed,busy;
        CpuResult(List<Process> p){processes=p;completion=new int[p.size()];first=new int[p.size()];Arrays.fill(first,-1);}
        public int tat(int i){return completion[i]-processes.get(i).arrival;}
        public int wt(int i){return tat(i)-processes.get(i).burst;}
        public int rt(int i){return first[i]-processes.get(i).arrival;}
        public double avg(int metric){long sum=0;for(int i=0;i<processes.size();i++)sum+=metric==0?tat(i):metric==1?wt(i):rt(i);return (double)sum/processes.size();}
        public double utilization(){return 100.0*busy/elapsed;}
        public double throughput(){return (double)processes.size()/elapsed;}
        void add(int i,int start,int end){if(end<=start)return; if(!segments.isEmpty()){Segment last=segments.get(segments.size()-1);if(last.process==i&&last.end==start){last.end=end;return;}}segments.add(new Segment(i,start,end));}
    }
    public static CpuResult cpu(Algorithm a,List<Process> input){
        if(!a.cpu||input.isEmpty())throw new IllegalArgumentException("CPU algorithm and processes required.");
        List<Process> p=new ArrayList<>(input);CpuResult r=new CpuResult(p);int n=p.size(),t=0,done=0;int[] rem=new int[n];
        for(int i=0;i<n;i++){Process x=p.get(i);if(x.arrival<0||x.burst<=0||x.priority<0)throw new IllegalArgumentException("Invalid process.");rem[i]=x.burst;r.busy+=x.burst;}
        while(done<n){int best=-1,next=Integer.MAX_VALUE;
            for(int i=0;i<n;i++){if(rem[i]==0)continue;Process x=p.get(i);if(x.arrival>t){next=Math.min(next,x.arrival);continue;}
                if(best<0){best=i;continue;}Process y=p.get(best);int c=Integer.compare(a==Algorithm.PRIORITY?x.priority:x.burst,a==Algorithm.PRIORITY?y.priority:y.burst);
                if(c<0||(c==0&&x.arrival<y.arrival))best=i;
            }
            if(best<0){r.add(-1,t,next);t=next;continue;}
            if(r.first[best]<0)r.first[best]=t;
            int duration=rem[best];if(a==Algorithm.PRIORITY&&next!=Integer.MAX_VALUE)duration=Math.min(duration,next-t);
            r.add(best,t,t+duration);t+=duration;rem[best]-=duration;
            if(rem[best]==0){r.completion[best]=t;done++;}
        }r.elapsed=t;return r;
    }
    public static class Step {
        public final int from,to; public final String type; public final boolean service,wrap;
        Step(int from,int to,String type,boolean service,boolean wrap){this.from=from;this.to=to;this.type=type;this.service=service;this.wrap=wrap;}
        public int distance(){return Math.abs(to-from);}
    }
    public static class DiskResult {
        public final int head,size;public final List<Step> steps=new ArrayList<>();public final List<Integer> order=new ArrayList<>();public long total;
        DiskResult(int head,int size){this.head=head;this.size=size;}
        void move(int target,String type,boolean service,boolean wrap){int from=steps.isEmpty()?head:steps.get(steps.size()-1).to;Step s=new Step(from,target,type,service,wrap);steps.add(s);total+=s.distance();if(service)order.add(target);}
        public double average(){return (double)total/order.size();}
    }
    public static DiskResult disk(Algorithm a,List<Integer> queue,int head,int size,boolean up){
        if(a.cpu||queue.isEmpty()||size<2||head<0||head>=size)throw new IllegalArgumentException("Invalid disk configuration.");
        DiskResult r=new DiskResult(head,size);
        if(a==Algorithm.FCFS){
            FCFSDiskScheduleResult fcfs = new FCFSDiskScheduler().schedule(head, queue, size);
            List<Integer> path = fcfs.getSeekPath();
            List<Integer> movements = fcfs.getMovements();
            for(int i=0;i<fcfs.getServiceOrder().size();i++){
                int from = path.get(i), to = path.get(i+1);
                r.steps.add(new Step(from,to,"Service",true,false));
                r.order.add(to);
                r.total += movements.get(i);
            }
            if(r.total != fcfs.getTotalMovement())
                throw new IllegalStateException("FCFS movement total mismatch.");
            return r;
        }
        for(int v:queue)if(v<0||v>=size)throw new IllegalArgumentException("Invalid cylinder.");
        List<Integer> same=new ArrayList<>(),ahead=new ArrayList<>(),other=new ArrayList<>();
        for(int v:queue){if(v==head)same.add(v);else if((v>head)==up)ahead.add(v);else other.add(v);}
        Comparator<Integer> cmp=up?Comparator.naturalOrder():Comparator.reverseOrder();ahead.sort(cmp);other.sort(cmp);
        for(int v:same)r.move(v,"Service",true,false);for(int v:ahead)r.move(v,"Service",true,false);
        if(!other.isEmpty()){
            if(a==Algorithm.CSCAN){int boundary=up?size-1:0,wrap=up?0:size-1;int last=r.steps.isEmpty()?head:r.steps.get(r.steps.size()-1).to;
                if(last!=boundary)r.move(boundary,"Boundary",false,false);r.move(wrap,"Wrap",false,true);
                for(int v:other)r.move(v,"Service",true,false);
            }else{r.move(other.get(0),"Wrap + service",true,true);for(int i=1;i<other.size();i++)r.move(other.get(i),"Service",true,false);}
        }return r;
    }
    public static void main(String[] args){ // independent regression checks
        List<Process> p=Arrays.asList(new Process("P1",2,5,3),new Process("P2",3,2,1),new Process("P3",4,1,1));
        CpuResult pr=cpu(Algorithm.PRIORITY,p),sj=cpu(Algorithm.SJF,p);
        check(Arrays.equals(pr.completion,new int[]{10,5,6}),"priority completion");check(pr.segments.get(0).process==-1&&pr.segments.get(0).end==2,"idle");check(pr.rt(0)==0&&pr.rt(2)==1,"response");check(Arrays.equals(sj.completion,new int[]{7,10,8}),"SJF completion");
        List<Integer> q=Arrays.asList(10,90,20,80,50,50);DiskResult cl=disk(Algorithm.CLOOK,q,50,100,true),cs=disk(Algorithm.CSCAN,q,50,100,true),fc=disk(Algorithm.FCFS,q,50,100,true);
        check(cl.total==130&&cl.order.equals(Arrays.asList(50,50,80,90,10,20)),"C-LOOK up");check(cs.total==168,"C-SCAN up");check(fc.total==280,"FCFS");
        check(disk(Algorithm.CLOOK,q,50,100,false).total==130,"C-LOOK down");check(disk(Algorithm.CSCAN,q,50,100,false).total==168,"C-SCAN down");
        check(disk(Algorithm.CSCAN,Arrays.asList(70,80),50,100,true).total==30,"no unnecessary wrap");
        check(disk(Algorithm.CLOOK,Arrays.asList(10,20),50,100,true).total==50,"wrap only");System.out.println("All scheduling regression tests passed.");
    }
    private static void check(boolean b,String name){if(!b)throw new AssertionError(name);}
}
