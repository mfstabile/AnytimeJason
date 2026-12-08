import jason.asSyntax.*;
import jason.environment.TimeSteppedEnvironment;
import jason.environment.grid.GridWorldModel;
import jason.environment.grid.GridWorldView;
import jason.environment.grid.Location;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Random;
import java.util.logging.Logger;
import java.util.Iterator;
import java.util.LinkedList;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.File;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.*;

public class MarsEnv extends TimeSteppedEnvironment {

    public static final int GSize = 40; // grid size
    public static final int GARB  = 16; // garbage code in grid model
    public static final int BURNER  = 32; // burner code in grid model
    // public static final int InsectNumber = 90; // insect number
    public static final int maxSteps = 750; // step number


    public static final int AgNumber = 4; // agent number
    public static final int InsectNumber = 810; // insect number
    // public static final int maxTime = 16; // step time
    public static final int maxTime = 10; // step time

    private static final int repeat = 2;
    // private static final int percent = 1;



    private static long lastTimstamp = 0;

    private static final long[] repeatSeed = {249360558846778L,222667563868798L,9843089397272L};
    public static int[] captures;
    public static int captureTotal = 0;
    public static int pointsTotal = 0;
    public static int currentGarb = 1;
    public static int step = 0;
    private Literal garbL = Literal.parseLiteral("insect(insect" + 10 + "," + 11 + "," + 12 + "," + 13 + ")");
    private Literal agentLiteral = Literal.parseLiteral("agent(" + "agName" + "," + 0 + "," + 1 + "," + 2 + ")");
    private Literal burnerLiteral = Literal.parseLiteral("burner(burner" + 0 + "," + 1 + "," + 2 + "," + 3 + ")");

    public static final Term    pg = Literal.parseLiteral("pick(insect)");
    public static final Term    dg = Literal.parseLiteral("drop(insect)");
    // public static final Term    bg = Literal.parseLiteral("burn(garb)");

    public static final Term    ms = Literal.parseLiteral("move(s)");
    public static final Term    mn = Literal.parseLiteral("move(n)");
    public static final Term    mw = Literal.parseLiteral("move(w)");
    public static final Term    me = Literal.parseLiteral("move(e)");
    public static final Term    skip = Literal.parseLiteral("skip");

    static Logger logger = Logger.getLogger(MarsEnv.class.getName());

    private MarsModel model;
    private MarsView  view;
    static StepInformation currentStepInformation = null;
    PrintWriter out = null;

    @Override
    public void init(String[] args) {
        super.init(new String[] { "30000" } ); // set step timeout
        setOverActionsPolicy(OverActionsPolicy.ignoreSecond);
        model = new MarsModel();
        view  = new MarsView(model);
        model.setView(view);
        updateAgsPercept();
        try {
            String filepath = "execution log/Experimento9/anytime/"+InsectNumber+"-"+maxTime+"-"+AgNumber+"/"+repeat+"/env_log.csv";
            File f = new File(filepath);
            f.getParentFile().mkdirs();
            out = new PrintWriter(new BufferedWriter(new FileWriter(filepath, true)));
            System.out.println("CREATED OUT FILE");
            out.println("step,maxTimeTaken,insectsCaptured,pointsScored,acted,ag0timeTakenNano,avgTimeTakenNano,timeDiff");
        } catch (Exception ex) {
            System.out.println(ex);
            System.out.println("ERRO NO LOG-------------"+InsectNumber);
        }
    }

    private int getAgIdBasedOnName(String agName) {
        // if(AgNumber <= 1)
        //   return 0;

        return (Integer.parseInt(agName.substring(agName.length()-1,agName.length())))-1;
    }

    @Override
    public boolean executeAction(String ag, Structure action) {
        int agId = getAgIdBasedOnName(ag);

        currentStepInformation.stopTime(agId);
        long elapsedTime = currentStepInformation.elapsedTime(agId);
        long elapsedTimeNano = currentStepInformation.elapsedTimeNano(agId);
        // if(elapsedTime>maxTime){
        //   currentStepInformation.setActed(false);
        //   return false;
        // }

        try {
            if (action.getFunctor().equals("move_towards")) {
                int x = (int)((NumberTerm)action.getTerm(0)).solve();
                int y = (int)((NumberTerm)action.getTerm(1)).solve();
                model.moveTowards(agId,x,y);
            } else if (action.equals(ms)) {
                Location rLoc = model.getAgPos(agId);
                model.moveTowards(agId,rLoc.x,rLoc.y+1);
            } else if (action.equals(mn)) {
                Location rLoc = model.getAgPos(agId);
                model.moveTowards(agId,rLoc.x,rLoc.y-1);
            } else if (action.equals(mw)) {
                Location rLoc = model.getAgPos(agId);
                model.moveTowards(agId,rLoc.x-1,rLoc.y);
            } else if (action.equals(me)) {
                Location rLoc = model.getAgPos(agId);
                model.moveTowards(agId,rLoc.x+1,rLoc.y);
            } else if (action.equals(pg)) {
                return model.pickGarb(agId);
            } else if (action.equals(dg)) {
                model.dropGarb(agId);
            // } else if (action.equals(bg)) {
            //     model.burnGarb();
            } else if (action.equals(skip)) {
                // System.out.println(ag + " Skipped step: "+step);
            } else {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return true;
    }

    @Override
    protected void stepStarted(int step) {
        try {
            // Thread.sleep(200);
        } catch (Exception e) {
        }

        if(currentStepInformation != null){
          currentStepInformation.recordInformation();
        }

        currentStepInformation = new StepInformation();
    }

    @Override
    protected void stepFinished(int step, long time, boolean timeout) {
        // System.out.println("step time "+time);
        currentStepInformation.setInsectsCaptured(captureTotal);
        currentStepInformation.setPointsScored(pointsTotal);
        currentStepInformation.setStep(this.step);

        // System.out.println("begin stepFinished"+step);
        this.step++;

        if(step>maxSteps){

            try {
              out.close();
            }catch(Exception e){
              System.out.println("ERRO FECHANDO O LOG-------------");
            }
            for (int i = 0; i < 1000; i++) {
                model.random.nextInt();
            }
            long theSeed=0;
            // try
            // {
            //     Field field = Random.class.getDeclaredField("seed");
            //     field.setAccessible(true);
            //     AtomicLong scrambledSeed = (AtomicLong) field.get(model.random);   //this needs to be XOR'd with 0x5DEECE66DL
            //     theSeed = scrambledSeed.get();
            //     System.out.println("seed:"+ (theSeed ^ 0x5DEECE66DL));
            // }
            // catch (Exception e)
            // {
            //     //handle exception
            // }

            System.exit(0);
        }

        model.removeGarbage();
        model.updateGarbage();
        model.addGarbage();
        view.repaint();

        // try {
        //     Thread.sleep(200);
        // } catch (Exception e) {
        // }
    }

    @Override
    protected void updateAgsPercept() {
        clearPercepts();

        // Location burnerLoc = model.getAgPos(0);
        // Literal pos2 = Literal.parseLiteral("pos(burner," + burnerLoc.x + "," + burnerLoc.y + "," + step + ")");
        // addPercept(pos2);

        for (int i=0; i<AgNumber; i++) {
            String agName = "agent"+(i+1);
            clearPercepts(agName);
            Location rLoc = model.getAgPos(i);
            // Literal pos = Literal.parseLiteral("agent(" + agName + "," + rLoc.x + "," + rLoc.y + "," + step + ")");
            Literal pos = getAgentLiteral(agName,rLoc.x,rLoc.y,step);
            addPercept(pos);
            if(model.hasGarb(i)){
                addPercept(agName,Literal.parseLiteral("has(insect)"));
            }
            if (model.hasObject(GARB, rLoc)) {
                addPercept(agName,Literal.parseLiteral("at(insect)"));
            }
        }

        for (Burner burner : model.burnerList) {
            Literal burnerL = getBurnerLiteral(burner,step);
            // Literal burnerL = Literal.parseLiteral("burner(burner" + burner.id + "," + burner.x + "," + burner.y + "," + step + ")");
            addPercept(burnerL);
        }

        Literal stepL = Literal.parseLiteral("step(" + step + ")");
        addPercept(stepL);

        Literal gridL = Literal.parseLiteral("grid(" + GSize + ")");
        addPercept(gridL);

        for (Garbage garb : model.garbageList) {
            Literal garbL = getGarbageLiteral(garb,step);
            // Literal garbL = Literal.parseLiteral("insect(insect" + garb.id + "," + garb.x + "," + garb.y + "," + step + ")");
            addPercept(garbL);
        }
    }

    private Literal getBurnerLiteral(Burner bur, int step){
      ListTerm lt = burnerLiteral.getAsListOfTerms().cloneLT();
      ListTerm ltLista = lt.getNext().getNext();
      ListTermImpl t0  = (ListTermImpl)ltLista.getTerm();
      t0.setTerm(new Atom("burner" + bur.id));
      // System.out.println(t0.getNext().getTerm());

      ListTermImpl t1  = (ListTermImpl)t0.getNext();
      t1.setTerm(new NumberTermImpl(bur.x));
      ListTermImpl t2  = (ListTermImpl)t1.getNext();
      t2.setTerm(new NumberTermImpl(bur.y));
      ListTermImpl t3  = (ListTermImpl)t2.getNext();
      t3.setTerm(new NumberTermImpl(step));
      try{
          Literal novo = Literal.newFromListOfTerms(lt);
          return novo;
      }
      catch(Exception je){
        System.out.println(je);

      }
      return null;
    }

    private Literal getAgentLiteral(String agName, int x, int y, int step){
      ListTerm lt = agentLiteral.getAsListOfTerms().cloneLT();
      ListTerm ltLista = lt.getNext().getNext();
      ListTermImpl t0  = (ListTermImpl)ltLista.getTerm();
      t0.setTerm(new Atom(agName));
      // System.out.println(t0.getNext().getTerm());

      ListTermImpl t1  = (ListTermImpl)t0.getNext();
      t1.setTerm(new NumberTermImpl(x));
      ListTermImpl t2  = (ListTermImpl)t1.getNext();
      t2.setTerm(new NumberTermImpl(y));
      ListTermImpl t3  = (ListTermImpl)t2.getNext();
      t3.setTerm(new NumberTermImpl(step));
      try{
          Literal novo = Literal.newFromListOfTerms(lt);
          return novo;
      }
      catch(Exception je){
        System.out.println(je);

      }
      return null;
    }

    private Literal getGarbageLiteral(Garbage garb, int step){
      ListTerm lt = garbL.getAsListOfTerms().cloneLT();
      ListTerm ltLista = lt.getNext().getNext();
      ListTermImpl t0  = (ListTermImpl)ltLista.getTerm();
      t0.setTerm(new Atom("insect" + garb.id));
      // System.out.println(t0.getNext().getTerm());

      ListTermImpl t1  = (ListTermImpl)t0.getNext();
      t1.setTerm(new NumberTermImpl(garb.x));
      ListTermImpl t2  = (ListTermImpl)t1.getNext();
      t2.setTerm(new NumberTermImpl(garb.y));
      ListTermImpl t3  = (ListTermImpl)t2.getNext();
      t3.setTerm(new NumberTermImpl(step));
      try{
          Literal novo = Literal.newFromListOfTerms(lt);
          return novo;
      }
      catch(Exception je){
        System.out.println(je);

      }
      return null;
    }

    class Burner {

        int id;
        int x;
        int y;

        public Burner(int id, int x, int y) {
            this.id = id;
            this.x = x;
            this.y = y;
        }

        public boolean at(Location l){
            if (l.x == x && l.y == y) {
                return true;
            }
            return false;
        }

        public boolean at(int x2, int y2){
            if (x2 == x && y2 == y) {
                return true;
            }
            return false;
        }
    }

    class Garbage {

        int id;
        int x;
        int y;

        public Garbage(int x, int y) {
            this.id = currentGarb;
            currentGarb++;
            this.x = x;
            this.y = y;
        }

        public boolean at(Garbage g) {
            if (g.x == x && g.y == y) {
                return true;
            }
            return false;
        }

        public boolean at(Location l){
            if (l.x == x && l.y == y) {
                return true;
            }
            return false;
        }

        public boolean at(int x2, int y2){
            if (x2 == x && y2 == y) {
                return true;
            }
            return false;
        }
    }

    class StepInformation{
        private int step;
        private int insectsCaptured;
        private boolean acted = true;
        private int pointsScored = 0;
        private long startingTimeNano = 0;
        private long startingTime = 0;
        private long[] endingTime = new long[AgNumber];
        private long[] endingTimeNano = new long[AgNumber];

        public StepInformation(){
            startingTime = System.currentTimeMillis();
            startingTimeNano = System.nanoTime();
            // startingTime = System.nanoTime();
        }

        public void stopTime(int agID){
            endingTime[agID] = System.currentTimeMillis();
            endingTimeNano[agID] = System.nanoTime();
            // endingTime = System.nanoTime();
        }

        public void setActed(boolean ac){
            acted = ac;
        }

        public long elapsedTime(int agID){
            // return (endingTime - startingTime)/1000000;
            return (endingTime[agID] - startingTime);
        }

        public long elapsedTimeNano(int agID){
            // return (endingTime - startingTime)/1000000;
            return (endingTimeNano[agID] - startingTimeNano);
            // return (endingTime[agID] - startingTime);
        }

        public void setInsectsCaptured(int captures){
            insectsCaptured = captures;
        }

        public void setPointsScored(int points){
            pointsScored = points;
        }

        public void setStep(int step){
            this.step = step;
        }

        public void recordInformation(){
            long timeTakenNano = endingTimeNano[0] - startingTimeNano;
            long maxTimeTaken = endingTime[0] - startingTime;
            long avgTimeTaken = endingTimeNano[0] - startingTimeNano;
            for(int i=1; i < AgNumber; i++){
                long maxTimeTakenI = endingTime[i] - startingTime;
                avgTimeTaken+=endingTimeNano[i] - startingTimeNano;
                if (maxTimeTaken<maxTimeTakenI){
                  maxTimeTaken = maxTimeTakenI;
                }
            }
            avgTimeTaken/=AgNumber;
            out.println(step + "," + maxTimeTaken + "," + insectsCaptured + "," + pointsScored + "," + acted + "," + timeTakenNano + "," + avgTimeTaken + "," + (System.currentTimeMillis()-lastTimstamp));
            lastTimstamp = System.currentTimeMillis();
        }
    }

    class MarsModel extends GridWorldModel {

        public Random random = new Random(repeatSeed[repeat]);
        boolean[] hasInsect;
        long[] pickTime;
        int garbLimit = 5;

        LinkedList<Garbage> garbageList = new LinkedList<Garbage>();
        LinkedList<Burner> burnerList = new LinkedList<Burner>();
        LinkedList<Literal> burnerLiteralList = new LinkedList<Literal>();

        private MarsModel() {
            super(GSize, GSize, AgNumber);
            hasInsect = new boolean[AgNumber];
            pickTime = new long[AgNumber];
            captures = new int[AgNumber];
            // initial location of agents
            try {
                for (int i=0; i<AgNumber; i++) {
                    if(i==0)
                      setAgPos(i, 0, 0);
                    else if(i==1)
                      setAgPos(i, GSize-1, 0);
                    else if(i==2)
                      setAgPos(i, 0, GSize-1);
                    else
                      setAgPos(i, GSize-1, GSize-1);
                }
                // Location burnerLoc = new Location(GSize/2, GSize/2);

            } catch (Exception e) {
                e.printStackTrace();
            }

            // initial location of garbage
            for (int i = 0; i < InsectNumber; i++) {
                int x = random.nextInt(GSize-(2*garbLimit))+garbLimit;
                int y = random.nextInt(GSize-(2*garbLimit))+garbLimit;
                garbageList.add(new Garbage(x, y));
                add(GARB, x, y);
            }

            // location of burners
            burnerList.add(new Burner(0,0,0));
            add(BURNER, 0, 0);
            burnerList.add(new Burner(0,GSize-1,0));
            add(BURNER, GSize-1, 0);
            burnerList.add(new Burner(0,0,GSize-1));
            add(BURNER, 0, GSize-1);
            burnerList.add(new Burner(0,GSize-1,GSize-1));
            add(BURNER, GSize-1, GSize-1);

            addWall(garbLimit, garbLimit, GSize-garbLimit-1, GSize-garbLimit-1);

        }
        void deleteGarb(int x, int y) {
            Iterator<Garbage> it = garbageList.iterator();
            while (it.hasNext()) {
                if (it.next().at(new Garbage(x, y))) {
                    it.remove();
                    return;
                }
            }
        }

        void removeGarbage() {
            for (Garbage garb : garbageList) {
                remove(GARB, garb.x, garb.y);
            }
        }

        void updateGarbage() {
            boolean isAtAgentPosition = false;
            for (Garbage garb : garbageList) {
                isAtAgentPosition = false;
                // for (int i=0; i<AgNumber; i++) {
                //     if(garb.at(getAgPos(i))){
                //         isAtAgentPosition=true;
                //     }
                // }
                if(isAtAgentPosition)continue;

                switch (random.nextInt(5)) {
                    case 0:
                        if (!(garb.x + 1 == width-garbLimit)) {
                            garb.x++;
                        }
                        break;
                    case 1:
                        if (!(garb.y + 1 == height-garbLimit)) {
                            garb.y++;
                        }
                        break;
                    case 2:
                        if (garb.x > garbLimit) {
                            garb.x--;
                        }
                        break;
                    case 3:
                        if (garb.y > garbLimit) {
                            garb.y--;
                        }
                        break;
                }
            }
        }

        void addGarbage() {
            for (Garbage garb : garbageList) {
                add(GARB, garb.x, garb.y);
            }
        }

        void nextSlot() throws Exception {
            Location r1 = getAgPos(0);
            r1.x++;
            if (r1.x == getWidth()) {
                r1.x = 0;
                r1.y++;
            }
            // finished searching the whole grid
            if (r1.y == getHeight()) {
                return;
            }
        }

        void moveTowards(int agent, int x, int y) throws Exception {
            Location r1 = getAgPos(agent);
            if (r1.x < x && r1.x+1<GSize)
                r1.x++;
            else if (r1.x > x && r1.x>0)
                r1.x--;
            if (r1.y < y && r1.y+1<GSize)
                r1.y++;
            else if (r1.y > y && r1.y>0)
                r1.y--;
            setAgPos(agent, r1);
            // setAgPos(0, getAgPos(0)); // just to draw it in the view
        }

        boolean pickGarb(int agent) {
            // agent location has garbage
            if (model.hasObject(GARB, getAgPos(agent))) {
                remove(GARB, getAgPos(agent));
                deleteGarb(getAgPos(agent).x, getAgPos(agent).y);
                pickTime[agent] = System.currentTimeMillis();
                // System.out.println(agent + " pick garb" + step);
                hasInsect[agent] = true;
                // captures[agent]++;
                // captureTotal++;
            } else{
                return false;
            }
            return true;
        }

        boolean hasGarb(int agent){
            return hasInsect[agent];
        }

        void dropGarb(int agent) {
            // System.out.println(agent + " dropping garb " + step);
            if (hasInsect[agent]) {

                hasInsect[agent] = false;
                long carryTime = System.currentTimeMillis() - pickTime[agent];
                // System.out.println(agent + " " + carryTime);
                if(atBurnerLocation(getAgPos(agent))){
                    captures[agent]++;
                    captureTotal++;
                    if(800-carryTime>0){
                        pointsTotal += 800-carryTime;
                    }
                }else{
                    add(GARB, getAgPos(agent));
                }
                while(garbageList.size()<InsectNumber){
                    int x = random.nextInt(GSize-(2*garbLimit))+garbLimit;
                    int y = random.nextInt(GSize-(2*garbLimit))+garbLimit;
                    garbageList.add(new Garbage(x, y));
                }
            }
        }
        void burnGarb() {
            // burner location has garbage
            while (model.hasObject(GARB, getAgPos(0))) {
                remove(GARB, getAgPos(0));
            }
        }

        boolean atBurnerLocation(Location l){
            for (Burner burner : burnerList) {
                if(burner.at(l)) return true;
            }
            return false;
        }
    }

    class MarsView extends GridWorldView {

        public MarsView(MarsModel model) {
            super(model, "Mars World", 600);
            defaultFont = new Font("Arial", Font.BOLD, 12); // change default font
            setVisible(false);
            repaint();
        }

        /** draw application objects */
        @Override
        public void draw(Graphics g, int x, int y, int object) {
            // switch (object) {
            //     case MarsEnv.GARB: drawGarb(g, x, y); break;
            //     case MarsEnv.BURNER: drawBurner(g, x, y); break;
            // }
        }

        @Override
        public void drawObstacle(Graphics g, int x, int y) {
            g.setColor(new Color(92,169,4));
            g.fillRect(x * cellSizeW + 1, y * cellSizeH+1, cellSizeW-1, cellSizeH-1);
            // g.setColor(Color.black);
            // g.drawRect(x * cellSizeW + 2, y * cellSizeH+2, cellSizeW-4, cellSizeH-4);
        }

        @Override
        public void drawAgent(Graphics g, int x, int y, Color c, int id) {
            // String label = "A"+(id);
            // c = Color.yellow;
            // if (id > 0) {
            //     c = Color.yellow;
            //     if (((MarsModel)model).hasInsect[id]) {
            //         label += " - I";
            //         c = Color.orange;
            //     }
            // }
            // super.drawAgent(g, x, y, c, -1);
            // g.setColor(Color.black);
            // super.drawString(g, x, y, defaultFont, label);
        }

        public void drawGarb(Graphics g, int x, int y) {
            // super.drawAgent(g, x, y, Color.DARK_GRAY, 0);
            // g.setColor(Color.white);
            // drawString(g, x, y, defaultFont, "I");
        }

        public void drawBurner(Graphics g, int x, int y) {
            g.setColor(new Color(0, 100, 255));
            g.fillRect(x * cellSizeW + 1, y * cellSizeH+1, cellSizeW-1, cellSizeH-1);
            g.setColor(Color.darkGray);
            g.drawRect(x * cellSizeW + 2, y * cellSizeH+2, cellSizeW-4, cellSizeH-4);
        }
    }
}
