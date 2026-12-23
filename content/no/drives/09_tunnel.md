# Norway - a long motorway tunnel: the tunnel sign, lights and distance, the emergency phone and exit signs,
# a standing queue in the tunnel, and coming out into bright light. Format: content/DRIVES.md
ID: tunnel
T: Gjennom en lang tunnel || Through a long tunnel
D: Inn i tunnelen, avstand, nødtelefon og nødutgang, en kø som står stille i tunnelen, og ut i sterkt lys. || Into the tunnel, keeping your distance, the emergency phone and exit, a standing queue in the tunnel, and out into bright light.
W: day
L: 1500

@0 road motorway lanes=2
@0 speed 80

# 1. A tunnel ahead: lights and distance
@150 sign right 122
@125 ask tu-31
@285 ask tu-03
@330 tunnel to=1300

# 2. Signs in the tunnel: an emergency phone and an emergency exit
@480 sign right 605 x=10.5
@452 ask tu-07
@640 sign right 570 x=10.5
@612 ask tu-06

# 3. The traffic ahead has stopped in the tunnel
@0 car colour=1 always : 5.4,812 | wait 62s | 4s~ 5.4,830 | 40s 5.4,1700
@0 van colour=3 always : 5.4,820 | wait 61s | 4s~ 5.4,840 | 40s 5.4,1710
@0 car colour=4 always : 1.8,806 | wait 60s | 4s~ 1.8,825 | 40s 1.8,1690
@0 truck colour=2 always : 1.8,815 | wait 59s | 4s~ 1.8,835 | 40s 1.8,1700
@760 speed 30
@800 stop 1
@800.3 ask tu-02
@800.6 stop 1
@800.9 ask tu-04
@801.2 stop 1
@801.5 ask tu-05
@801.8 stop 12
@830 speed 80

# 4. Out of the tunnel into the light
@1282 ask tu-11
