# In a city with trams: meeting and overtaking trams, a tram that must give way to us, a tram at a junction with no
# signs, and a roundabout.
ID: city
T: Spårvagnar och cirkulationsplats || Trams and a roundabout
D: I staden med spårvagnar: möten, omkörning, korsningar med spårväg och en cirkulationsplats. || In the city with trams: meeting and overtaking them, junctions with tram tracks, and a roundabout.
L: 1040

@0 road town lanes=2
@0 speed 40
@0 tramway to=520 x=1.6
@0 tramway to=520 x=-1.6

# 1. Meeting a tram.
@60 tram face=front : -1.6,200 | 60s -1.6,-298
@100 ask ra-11

# 2. Overtaking a tram going our way.
@0 tram always : 1.6,120 | 51.4s 1.6,480
@250 ask pl-24

# 3. Tram tracks cross the road ahead; the give-way sign faces the tram.
@520 road town
@580 sign right A37
@555 ask sign-A37
@640 junction both give=them tram=yes
@0 tram always face=left : 20,641.7 | wait 75s | 12s -40,641.7
@615 ask ra-18

# 4. A junction with no signs: a tram is coming.
@760 junction both tram=yes
@686 tram face=right : -60,758.3 | 16s 60,758.3
@738 ask rw-12
@752.5 stop 7

# 5. A roundabout.
@840 sign right A30
@815 ask sign-A30
@932 sign right B1,D3
@905 ask pl-11
@890 speed 25
@950 roundabout r=9
@907 car colour=6 : -10.8,956.2 | 0.70s -12.4,951.6 | 0.70s -12.1,946.8 | 0.70s -9.9,942.4 | 0.70s -6.3,939.2 | 0.70s -1.6,937.6 | 0.70s 3.2,937.9 | 0.70s 7.6,940.1 | 0.70s 10.8,943.8 | 0.70s 12.4,948.4 | 4s 50,948.3
@925 ask rw-81
@921 car colour=1 : -10.8,956.2 | 0.70s -12.4,951.6 | 0.70s -12.1,946.8 | 0.70s -9.9,942.4 | 0.70s -6.3,939.2 | 0.70s -1.6,937.6 | 0.70s 3.2,937.9 | 0.70s 7.6,940.1 | 0.70s 10.8,943.8 | 0.70s 12.4,948.4 | 4s 50,948.3
@930.3 stop 1
@930.6 ask rw-09 li-27 li-28
@930.9 stop 3
@933 cut 970
