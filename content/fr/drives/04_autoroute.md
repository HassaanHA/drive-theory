# France - motorway: a tunnel, a queue, an ambulance, and the exit. Format: content/DRIVES.md
ID: autoroute
T: Autoroute, tunnel et bouchon || Motorway, tunnel and a queue
D: Un tunnel, un ralentissement, une ambulance qui remonte la file et la sortie. || A tunnel, a slowdown, an ambulance coming up the queue and the exit.
W: day
L: 1500

@0 road motorway lanes=2
@0 speed 120
@40 ask sp-04

# 1. A tunnel: dipped headlights
@150 sign right C111
@125 ask tu-01
@320 tunnel to=700
@300 speed 100

# 2. A queue ahead
@755 ask mw-26
@800 speed 60

# 3. The end of the queue: both lanes move apart to leave a corridor, an ambulance comes through
@1040 car colour=1 always : 5.4,1090 | 5s 5.4,1097 | 5s~ 6.2,1104 | wait 24s | 6s~ 5.4,1162 | 16.7s 5.4,1510
@1040 truck colour=2 always : 5.4,1100 | 5s 5.4,1107 | 5s~ 6.2,1114 | wait 24s | 6s~ 5.4,1172 | 16.7s 5.4,1525
@1040 car colour=4 always : 1.8,1094 | 5s 1.8,1101 | 5s~ 0.9,1108 | wait 24s | 6s~ 1.8,1170 | 16.7s 1.8,1518
@1040 van colour=0 always : 1.8,1104 | 5s 1.8,1111 | 5s~ 0.9,1118 | wait 24s | 6s~ 1.8,1180 | 16.7s 1.8,1535
@1050 ask mw-36
@1070 steer 6.2 len=20
@1080 ambulance : 3.6,1000 | 14s 3.6,1260 | 6s 1.8,1400 | 4s 1.8,1495
@1092 stop 1
@1092.3 ask rw-12
@1092.6 stop 1
@1092.9 ask pr-01
@1093.2 stop 6
@1093.5 ask mw-33
@1093.8 stop 20
@1100 steer 5.4 len=25
@1110 speed 80

# 4. The exit
@1375 ask mw-05 mw-18
