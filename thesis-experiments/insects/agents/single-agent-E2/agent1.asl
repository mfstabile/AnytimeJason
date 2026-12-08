// mars robot 1\

/* Initial beliefs */
at(P) :- .my_name(Ag) & pos(P,X,Y) & pos(Ag,X,Y).

/* Initial goal */
@default +default<- skip.

!createFilters.

//!moveTowardsInsects.

/* Plans */

+!createFilters <- .filter.create(insect,0,[[0,ne,insect]]); !!moveTowardsInsects.


+!moveTowardsInsects : at(insect) <- !capture.

@lb[priority(1)]
+!moveTowardsInsects : .my_name(Ag) & agent(Ag,AX,AY,S) &
                       .count(insect(_,IX,IY,S) & IX>AX,InsectsE) &
                       .count(insect(_,IX,IY,S) & IX<AX,InsectsW) &
                       .count(insect(_,IX,IY,S) & IY>AY,InsectsS) &
                       .count(insect(_,IX,IY,S) & IY<AY,InsectsN)
                    <- if (.max([InsectsE,InsectsW,InsectsS,InsectsN],InsectsE)) { move(e); }
                       if (.max([InsectsE,InsectsW,InsectsS,InsectsN],InsectsW)) { move(w); }
                       if (.max([InsectsE,InsectsW,InsectsS,InsectsN],InsectsS)) { move(s); }
                       if (.max([InsectsE,InsectsW,InsectsS,InsectsN],InsectsN)) { move(n); }
                       !moveTowardsInsects.

+!moveTowardsInsects <- skip; !moveTowardsInsects.

-!moveTowardsInsects <- !moveTowardsInsects.


+!capture : .my_name(Ag) & agent(Ag,MyX,MyY,_) &
            .setof(g(((BurnX-MyX)**2)+((BurnY-MyY)**2),BurnX,BurnY),burner(BurnID,BurnX,BurnY,_),BurnList) &
            .min(BurnList,g(Dist,XNearDisp,YNearDisp))
          <- !pickInsect;
             !goTo(XNearDisp,YNearDisp);
             drop(insect);
             !moveTowardsInsects.
+!capture : agent(Ag,MyX,MyY,_) <- .print("no burners");skip; !capture.
+!capture : burner(BurnID,BurnX,BurnY,_) <- .print("no agentPosition");skip; !capture.
+!capture <- .print("no perceptions");skip; !capture.
-!capture <- !capture.

+!pickInsect : has(insect) <- true.
+!pickInsect <- pick(insect); !pickInsect.

-!pickInsect : has(insect) <- true.
-!pickInsect : at(insect) <- !pickInsect.
-!pickInsect <- !moveTowardsInsects.

+!goTo(X,Y) : .my_name(Ag) & agent(Ag,X,Y,_) <- true.
+!goTo(X,Y) : .my_name(Ag) & agent(Ag,MyX,MyY,_) & X>MyX <- move(e); !goTo(X,Y).
+!goTo(X,Y) : .my_name(Ag) & agent(Ag,MyX,MyY,_) & X<MyX <- move(w); !goTo(X,Y).
+!goTo(X,Y) : .my_name(Ag) & agent(Ag,MyX,MyY,_) & Y>MyY <- move(s); !goTo(X,Y).
+!goTo(X,Y) : .my_name(Ag) & agent(Ag,MyX,MyY,_) & Y<MyY <- move(n); !goTo(X,Y).
-!goTo(X,Y) <- !goTo(X,Y).
