# Finland - who gives way at junctions. Format: content/DRIVES.md
ID: junctions
T: Väistäminen risteyksissä || Väjning i korsningar || Giving way at junctions
D: Etuajo-oikeutettu tie, sivutieltä hidastamatta tuleva auto, etuajo-oikeus päättyy, tasa-arvoiset risteykset, väistämisvelvollisuus, pakollinen pysähtyminen ja pimeät liikennevalot. || Väg med förkörsrätt, en bil från en sidoväg som inte saktar in, förkörsrätten upphör, likvärdiga korsningar, väjningsplikt, stopplikt och släckta trafikljus. || A priority road, a car from a side road that doesn't slow down, the end of the priority road, equal junctions, give way, stop and traffic lights that are switched off.
W: day
L: 1240

@0 road town
@0 speed 50
@10 car colour=5 : -1.6,190 | 13s -1.6,10

# 1. A priority road: a side road on the right, and a car waiting in it
@20 ask rw-21
@50 sign right B1
@120 sign right A22.3
@95 ask rw-67
@170 junction right give=them
@100 car colour=2 always blink=left face=left : 7.1,171.7 | wait 30s

# 2. A car from a side road on the left does not seem to slow down
@330 junction left give=them
@270 car colour=4 : -16,328.3 | 2.5s -10,328.3 | 3s~ -7.0,328.3 | wait 20s
@308 ask rw-65
@296 speed 30
@335 speed 50

# 3. The priority road ends; an equal junction: a car from the right
@400 sign right B2
@375 ask rw-22
@470 sign right A21
@445 ask rw-66
@560 junction both
@515 car colour=6 : 13,561.7 | 6.2s -18,561.7
@530 ask rw-01
@552 stop 1.5

# 4. Another equal junction: a car from the left waits, as we are on its right
@680 junction both
@636 car colour=3 : -18,678.3 | 3s~ -6.2,678.3 | wait 30s
@660 ask rw-39
@650 speed 30
@690 speed 50

# 5. A give-way sign: cars from both sides
@840 junction both give=us
@831 sign right B5
@805 ask rw-23 rw-17
@800 car colour=3 : -16,838.3 | 6s 25,838.3
@803 van colour=1 : 17,841.7 | 6.5s -24,841.7
@832.5 stop 3.5

# 6. A stop sign
@1000 junction both give=stop
@991 sign right B6
@970 ask rw-24 rw-25
@992.5 stop 4
@990 car colour=1 : -20,998.3 | wait 0.5s | 5s 22,998.3

# 7. Traffic lights switched off, with a give-way sign
@1160 junction both
@1154.5 lights right trigger=1130 off@-99
@1147 sign right B5
@1130 ask rw-46
@1130 car colour=0 : 16,1161.7 | wait 1s | 7s -24,1161.7
@1151.6 stop 4
