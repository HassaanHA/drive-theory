# Finland - a long motorway tunnel: the tunnel and distance signs, headlights, the emergency phone and stopping place,
# a standing queue in the tunnel, and the end of the tunnel. Format: content/DRIVES.md
ID: tunnel
T: Moottoritietunneli || Motorvägstunnel || A motorway tunnel
D: Tunneliin ajo, turvaväli, hätäpuhelin ja hätäpysäyttämispaikka sekä seisova jono tunnelissa. || Infart i tunneln, avstånd, nödtelefon och nödstoppsplats, och en stillastående kö i tunneln. || Entering a tunnel, keeping your distance, the emergency phone and stopping place, and a standing queue in the tunnel.
L: 1500

@0 road motorway lanes=2
@0 speed 80

# 1. A tunnel ahead, with a minimum distance sign.
@150 sign right E19
@125 ask sign-E19
@230 sign right C47
@205 ask mw-27
@285 ask li-29
@330 tunnel to=1300

# 2. Signs in the tunnel: an emergency phone and an emergency stopping place.
@480 sign right G21 x=10.5
@452 ask sign-G21
@640 sign right E21 x=10.5
@612 ask mw-31

# 3. The traffic ahead has stopped in the tunnel.
@0 car colour=1 always : 5.4,812 | wait 62s | 4s~ 5.4,830 | 40s 5.4,1700
@0 van colour=3 always : 5.4,820 | wait 61s | 4s~ 5.4,840 | 40s 5.4,1710
@0 car colour=4 always : 1.8,806 | wait 60s | 4s~ 1.8,825 | 40s 1.8,1690
@0 truck colour=2 always : 1.8,815 | wait 59s | 4s~ 1.8,835 | 40s 1.8,1700
@760 speed 30
@800 stop 1
@800.3 ask mw-29
@800.6 stop 1
@800.9 ask mw-28
@801.2 stop 1
@801.5 ask ac-33
@801.8 stop 12
@830 speed 80

# 4. Out of the tunnel.
@1304 sign right E20
@1282 ask sign-E20
