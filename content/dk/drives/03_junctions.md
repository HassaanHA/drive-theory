# Denmark - who gives way at junctions. Format: content/DRIVES.md
ID: junctions
T: Vigepligt i kryds || Giving way at junctions
D: Hovedvej, en vigepligtstavle på hovedvejen, højre vigepligt, en stoptavle og et lyskryds uden strøm. || A main road, a give-way sign on the main road, the right-hand rule, a stop sign and traffic lights that are switched off.
W: day
L: 1000

@0 road town
@0 speed 50
@10 car colour=5 : -1.6,190 | 13s -1.6,10

# 1. A main road: a car waits in a side road on the right
@20 ask rw-13
@50 sign right B16
@170 junction right give=them
@145 ask rw-40
@100 car colour=2 always blink=left face=left : 7.1,171.7 | wait 30s

# 2. Still on the main road, but this junction has a give-way sign facing us
@330 junction both give=us
@321 sign right B11
@310 ask rw-41 rw-11
@300 car colour=4 : -16,328.3 | 6s 25,328.3
@298 van colour=1 : 17,331.7 | 6.5s -24,331.7
@322.5 stop 3.5

# 3. The main road ends
@400 ask rw-14
@430 sign right B17

# 4. A T-junction without signs: a car comes out on the right
@560 junction right
@530 ask rw-33
@512 car colour=6 blink=left : 12,561.7 | 2s 6,561.7 | 2.5s~ -1.6,558 | 12s -1.6,440
@552 stop 4

# 5. A stop sign: stop at the line, then edge forward to see
@720 junction both give=stop
@711 sign right B13
@690 ask rw-12
@712.5 stop 2.5
@712.8 ask mk-17
@714.5 stop 5
@712 car colour=3 : -20,718.3 | wait 4.5s | 5s 22,718.3

# 6. Traffic lights switched off, with a give-way sign
@880 junction both
@874.5 lights right trigger=850 off@-99
@867 sign right B11
@850 ask rw-39
@850 car colour=0 : 16,881.7 | wait 1s | 7s -24,881.7
@871.6 stop 4
