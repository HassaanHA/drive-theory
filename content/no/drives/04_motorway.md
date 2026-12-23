# Norway - motorway: the right lane, a tunnel, a queue with an ambulance, and the exit. Format: content/DRIVES.md
ID: motorway
T: Motorveg, tunnel og kø || Motorway, tunnel and queue
D: Kjør i høyre felt, en tunnel, en kø der bilene lager plass for en ambulanse, og så avkjøringen. || Keeping right, a tunnel, a queue where cars make room for an ambulance, then the exit.
W: day
L: 1500

@0 road motorway lanes=2
@0 speed 110
@40 ask pl-02

# 1. A tunnel: lights on, keep right
@150 sign right 122
@125 ask tu-01
@320 tunnel to=700
@300 speed 100
@450 ask tu-13

# 2. A queue ahead
@780 sign right 149
@755 ask ss-11
@790 ask mw-19
@800 speed 60

# 3. The end of the queue: both lanes move apart to leave room, an ambulance comes through
@1040 car colour=1 always : 5.4,1090 | 5s 5.4,1097 | 5s~ 6.2,1104 | wait 24s | 6s~ 5.4,1162 | 16.7s 5.4,1510
@1040 truck colour=2 always : 5.4,1100 | 5s 5.4,1107 | 5s~ 6.2,1114 | wait 24s | 6s~ 5.4,1172 | 16.7s 5.4,1525
@1040 car colour=4 always : 1.8,1094 | 5s 1.8,1101 | 5s~ 0.9,1108 | wait 24s | 6s~ 1.8,1170 | 16.7s 1.8,1518
@1040 van colour=0 always : 1.8,1104 | 5s 1.8,1111 | 5s~ 0.9,1118 | wait 24s | 6s~ 1.8,1180 | 16.7s 1.8,1535
@1070 steer 6.2 len=20
@1080 ambulance : 3.6,1000 | 14s 3.6,1260 | 6s 1.8,1400 | 4s 1.8,1495
@1092 stop 1
@1092.3 ask mw-17
@1092.6 stop 27
@1100 steer 5.4 len=25
@1110 speed 80

# 4. The exit
@1375 ask mw-07 mw-30
