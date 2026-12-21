# A long motorway tunnel: what to do before entering, the emergency phone and exit signs, and a queue inside.
ID: tunnel
T: Lång tunnel || A long tunnel
D: En lång motorvägstunnel: inför tunneln, nödtelefon och nödutgång, och kö i tunneln. || A long motorway tunnel: before you enter, the emergency phone and exit, and a queue inside.
L: 1400

@0 road motorway lanes=2
@0 speed 80

# 1. A tunnel ahead.
@150 sign right A26
@125 ask sign-A26
@262 ask ac-26
@320 tunnel to=1250

# 2. Signs on the tunnel wall: an emergency phone and an emergency exit.
@480 sign right E27 x=10.5
@452 ask ac-27
@640 sign right E29 x=10.5
@612 ask ac-28

# 3. A queue builds up in the tunnel and stops.
@0 car colour=1 always : 5.4,812 | wait 58s | 4s~ 5.4,830 | 40s 5.4,1700
@0 van colour=3 always : 5.4,820 | wait 57s | 4s~ 5.4,840 | 40s 5.4,1710
@0 car colour=4 always : 1.8,806 | wait 56s | 4s~ 1.8,825 | 40s 1.8,1690
@0 truck colour=2 always : 1.8,815 | wait 55s | 4s~ 1.8,835 | 40s 1.8,1700
@760 speed 30
@800 stop 1
@800.3 ask pa-55
@800.6 stop 1
@800.9 ask ac-30
@801.2 stop 1
@801.5 ask ac-29
@801.8 stop 10
