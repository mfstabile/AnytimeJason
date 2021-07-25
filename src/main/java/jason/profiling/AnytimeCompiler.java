package jason.profiling;

import org.apache.commons.math3.random.EmpiricalDistribution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AnytimeCompiler {

    private AnytimeProfiler ap = null;
    private HashMap<String, EmpiricalDistribution> distributionMap = new HashMap<>();
    private HashMap<String,Long> allocationTimeMap = new HashMap<>();
    private ArrayList<ComponentAllocation> allocationMap = new ArrayList<>();

    public AnytimeCompiler(AnytimeProfiler ap){
        this.ap = ap;
        for(Map.Entry<String, ArrayList<Long>> entry : ap.getTimeMap().entrySet()) {
            String key = entry.getKey();
//            System.out.println(key);
            ArrayList<Long> value = entry.getValue();
            EmpiricalDistribution ep = new EmpiricalDistribution(value.size());
            ep.load(value.stream().mapToDouble(d->d).toArray());
            distributionMap.put("time"+key,ep);
        }
        for(Map.Entry<String, ArrayList<Integer>> entry : ap.getOccurrenceMap().entrySet()) {
            String key = entry.getKey();

            ArrayList<Integer> value = entry.getValue();
            EmpiricalDistribution ep = new EmpiricalDistribution(value.size());
            ep.load(value.stream().mapToDouble(d->d).toArray());
            distributionMap.put("occurrence"+key,ep);
        }
    }

    public HashMap<String,Long> getAllocationTimeMap(){
        return allocationTimeMap;
    }

    public void calculateExecutionTimes(int responseTimeMilis) {

        //perceptions
        double timepercept = getNumericalMean("timepercept");
        double occurrencepercepts = get95ICP("occurrencepercepts");
        double timeclearPercepts = getNumericalMean("timeclearPercepts");
        allocationMap.add(new ComponentAllocation("perception",occurrencepercepts,timepercept,timeclearPercepts));

        //messages
        double timemessage = getNumericalMean("timemessage");
        double occurrencemessages = get95ICP("occurrencemessages");
        double timecheckMail = getNumericalMean("timecheckMail");
        allocationMap.add(new ComponentAllocation("message",occurrencemessages,timemessage,timecheckMail));

        //event
        double timeevent = getNumericalMean("timeevent");
        double occurrenceevents = get95ICP("occurrenceevents");
        allocationMap.add(new ComponentAllocation("deliberation",occurrenceevents,timeevent,0));

        //act
        //get time to execute
        double timeaction = getNumericalMean("timeaction");
        allocationMap.add(new ComponentAllocation("action",0,timeaction,0));

        long allocationTimeNano = responseTimeMilis;
        allocationTimeNano = (allocationTimeNano*1000000);
        System.out.println("allocationTimeNano:"+allocationTimeNano);
        double externalExecutionTime = get95ICP("timeexecuteExternal");
        System.out.println("externalExecutionTime:"+externalExecutionTime);
        allocationTimeNano = (long) (allocationTimeNano - externalExecutionTime);
        System.out.println("allocationTimeNano2:"+allocationTimeNano);
        allocationTimeNano = (allocationTimeNano/4);

        if (allocationTimeNano <= 0) {
            System.out.println("["+ap.getAgName()+"] There is not enough time to allocate");
            allocationTimeNano = 1;
        }

        for (int i = 0; i < allocationMap.size(); i++) {
            allocationMap.get(i).incrementTempTimeAllocated(allocationTimeNano);
            allocationMap.get(i).storeTimeAllocated();
        }
        printAllocation(allocationMap);

        long timeStep = allocationTimeNano/2;
        while (timeStep>10){
            boolean changed = false;
            for (int i = 0; i < allocationMap.size(); i++) {
                for (int j = 0; j < allocationMap.size(); j++) {
                    if(i==j)continue;

                    ComponentAllocation cai = allocationMap.get(i);
                    ComponentAllocation caj = allocationMap.get(j);
                    cai.incrementTempTimeAllocated(timeStep);
                    caj.incrementTempTimeAllocated(-timeStep);

                    if(overallTempQuality(allocationMap) > overallQuality(allocationMap)){
                        System.out.println("1-QT:"+overallTempQuality(allocationMap) + " _ Q:"+overallQuality(allocationMap));
                        cai.storeTimeAllocated();
                        caj.storeTimeAllocated();
                        System.out.println("2-QT:"+overallTempQuality(allocationMap) + " _ Q:"+overallQuality(allocationMap));
                        changed=true;
                    }else{
                        cai.resetTempTimeAllocated();
                        caj.resetTempTimeAllocated();
                    }
                }
            }
            if(!changed){
                timeStep/=2;
//                System.out.println("New timestep: "+timeStep);
            }else{
                changed=false;
            }
        }
//        printAllocation(allocationMap);

        for (int i = 0; i < allocationMap.size(); i++) {
            ComponentAllocation c = allocationMap.get(i);
            allocationTimeMap.put(c.componentName,c.timeAllocated);
        }
    }

    private double getNumericalMean(String key){
        double answer = 0;
        try{
            answer = distributionMap.get(key).getNumericalMean();
        }catch (Exception e){
            System.out.println("No information available on key: " + key);
            answer = 0;
        }
        return answer;
    }

    private double get95ICP(String key){
        double answer = 0;
        try{
            answer = distributionMap.get(key).inverseCumulativeProbability(0.95);
        }catch (Exception e){
            System.out.println("No information available on key: " + key);
            answer = 0;
        }
        return answer;
    }

    private double getCP(String key, double value){
        double answer = 100;
        try{
            answer = distributionMap.get(key).cumulativeProbability(value);
        }catch (Exception e){
            System.out.println("No information available on key: " + key);
            answer = 100;
        }
        return answer;
    }

    private void printAllocation(ArrayList<ComponentAllocation> allocations){
        System.out.println("--------------Allocation-------------");
        for (int i = 0; i < allocationMap.size(); i++) {
            System.out.println(allocationMap.get(i).toString());
        }
        System.out.println("Quality:"+(overallQuality(allocationMap)/10000));
        System.out.println("--------------End of Allocation-------------");
    }

    private double overallQuality(ArrayList<ComponentAllocation> allocations){
        double qual = 1;
        for (int i = 0; i < allocations.size(); i++) {
            qual*= allocations.get(i).getQuality();
        }
        return qual;
    }

    private double overallTempQuality(ArrayList<ComponentAllocation> allocations){
        double qual = 1;
        for (int i = 0; i < allocations.size(); i++) {
            qual*= allocations.get(i).getTempQuality();
        }
        return qual;
    }

    private class ComponentAllocation {
        private String componentName;
        private long timeAllocated;
        private double quality;
        private double occurence;
        private double averageTime;
        private double previousCost;
        private long tempTimeAllocated;
        private double tempQuality;

        public ComponentAllocation(String componentName, double occurrence, double averageTime, double previousCost){
            this.componentName = componentName;
            this.occurence = occurrence;
            this.averageTime = averageTime;
            this.timeAllocated = 0;
            this.tempTimeAllocated = 0;
            this.previousCost = previousCost;
        }


        public void storeTimeAllocated(){
            this.timeAllocated = this.tempTimeAllocated;
            calculateQuality();
        }

        public void resetTempTimeAllocated(){
            this.tempTimeAllocated = this.timeAllocated;
            calculateQuality();
        }

        public void incrementTempTimeAllocated(long time){
            double previous = this.timeAllocated;
            this.tempTimeAllocated = this.timeAllocated + time;
            calculateQuality();
        }

        public double getQuality(){
            return quality;
        }
        public double getTempQuality(){
            return tempQuality;
        }

        public String getComponentName(){
            return componentName;
        }

        public void calculateQuality(){
            if (componentName.equals("action")){
                quality = getCP("occurrenceaction",timeAllocated/averageTime) * 100;
                tempQuality = getCP("occurrenceaction",tempTimeAllocated/averageTime) * 100;
            }else{
                if(occurence==0) {
                    quality = 100;
                    tempQuality = 100;
                }
                else{
                    quality = (100*((timeAllocated-previousCost)/averageTime))/occurence;
                    tempQuality = (100*((tempTimeAllocated-previousCost)/averageTime))/occurence;

                    if(quality>100)quality=100;
                    if(quality<=0)quality=0.00001;

                    if(tempQuality>100)tempQuality=100;
                    if(tempQuality<=0)tempQuality=0.00001;
                }
            }
        }

        public String toString(){
            return componentName + " TimeAllocated:" + timeAllocated + " Quality:" + quality;
        }
    }
}
