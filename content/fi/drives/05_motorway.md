# Finland - the motorway: following distance, being overtaken, a queue, an emergency corridor and the end of the motorway. Format: content/DRIVES.md
ID: motorway
T: Moottoritiellä || På motorvägen || On the motorway
D: Turvaväli edellä ajavaan, ohittava auto, jono, pelastustie ja ambulanssi sekä moottoritien päättyminen. || Avstånd till framförvarande, en bil som kör om, kö, räddningsgata med en ambulans och motorvägens slut. || The gap to the car in front, a car overtaking us, a queue, an emergency corridor with an ambulance and the end of the motorway.
W: day
L: 1500

@0 road motorway
@0 speed 110

# 1. A car ahead: keep a gap of about three seconds
@0 car colour=1 always : 5.4,100 | 24.6s 5.4,854 | 2s 5.4,908 | 2s 5.4,950 | 2s 5.6,980 | 2s 6.2,998 | 2s 6.6,1004 | wait 29.4s | 6s~ 5.4,1062 | 120s 5.4,4000
@20 ask mw-26 sp-18

# 2. A car overtakes us in the left lane
@100 car colour=4 : 1.8,90 | 20.8s 1.8,840 | 2s 1.8,902 | 2s 1.8,950 | 2s 1.6,984 | 2s 1.0,1002 | 2s 0.7,1008 | wait 29.9s | 6s~ 1.8,1070 | 110s 1.8,4000
@290 ask mw-11 mw-09

# 3. Queues ahead
@650 sign right A8
@620 ask sign-A8
@730 speed 50

# 4. The traffic stops: hazard lights, and an emergency corridor
@0 truck colour=2 always : 6.7,1014 | wait 64s | 6s~ 5.4,1072 | 120s 5.4,4010
@0 van colour=0 always : 0.7,1018 | wait 64s | 6s~ 1.8,1078 | 110s 1.8,4010
@955 ask mw-19
@983 steer 6.5 len=14
@990 ambulance : 3.6,930 | 12s 3.6,1200 | 100s 3.6,4300
@997 stop 1
@997.3 ask mw-20
@997.6 stop 13.5
@1000 speed 70
@1020 steer 5.4 len=40

# 5. The motorway ends
@1400 sign right E16
@1375 ask sign-E16
