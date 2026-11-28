// REYES, Ryanne Aaliyah Nicole D. | 3ITE
// Verifies that the shared scheduler calls the individual FCFS implementation.
import java.util.Arrays;
import java.util.List;
public class FCFSIntegrationTest {
    private static int passed=0;
    public static void main(String[] args) {
        List<Integer> q=Arrays.asList(33,93,53,113,63,13);
        Scheduling.DiskResult r=Scheduling.disk(Scheduling.Algorithm.FCFS,q,73,200,true);
        check(r.order.equals(q),"FCFS preserves arrival order");
        check(r.total==300,"FCFS total movement");
        check(Math.abs(r.average()-50.0)<0.000001,"FCFS average seek distance");
        check(r.steps.size()==6,"one step per request");
        List<Integer> guiSample=Arrays.asList(33,93,53,113,63,13,143,83,123,173);
        Scheduling.DiskResult guiResult=Scheduling.disk(Scheduling.Algorithm.FCFS,guiSample,73,200,true);
        check(guiResult.total==580,"10-request FCFS GUI sample total");
        check(Math.abs(guiResult.average()-58.0)<0.000001,"10-request FCFS GUI sample average");
        check(guiResult.order.equals(guiSample),"10-request FCFS GUI sample order");
        int[] expected={40,60,40,60,50,50};
        long cumulative=0;
        for(int i=0;i<expected.length;i++) {
            Scheduling.Step s=r.steps.get(i); cumulative+=expected[i];
            check(s.distance()==expected[i],"movement step "+(i+1));
            check(s.to==q.get(i),"destination step "+(i+1));
        }
        check(cumulative==r.total,"cumulative total");
        List<Integer> other=Arrays.asList(10,90,20,80,50,50);
        check(Scheduling.disk(Scheduling.Algorithm.CLOOK,other,50,100,true).total==130,"C-LOOK unchanged");
        check(Scheduling.disk(Scheduling.Algorithm.CSCAN,other,50,100,true).total==168,"C-SCAN unchanged");
        System.out.println("All "+passed+" FCFS integration checks passed.");
    }
    private static void check(boolean ok,String name) {
        if(!ok) throw new AssertionError(name+" failed.");
        passed++; System.out.println("PASS: "+name);
    }
}
