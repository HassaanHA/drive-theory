import SwiftUI
import WidgetKit

// The home-screen widget of Drive Theory. The app (Kotlin, WidgetBridge.kt) writes the texts as JSON to the shared
// App Group; this extension only shows them. Keep these two names in step with WidgetBridge.kt.
private let appGroup = "group.com.drivetheory.app"
private let snapshotKey = "widgetSnapshot"

/// Mirrors WidgetSnapshot in commonMain (ui/widget/WidgetSnapshot.kt).
struct WidgetSnapshot: Decodable {
    let title: String
    let progress: String
    let readinessPercent: Int
    let readinessLabel: String
    let countdownByDay: [String: String]
    let countdownFallback: String
}

struct ProgressEntry: TimelineEntry {
    let date: Date
    let snapshot: WidgetSnapshot?

    /// The countdown for this entry's day, so it turns over at midnight without the app.
    var countdown: String {
        guard let snapshot else { return "" }
        return snapshot.countdownByDay[dayKey(date)] ?? snapshot.countdownFallback
    }
}

/// "2026-12-14", the key format of countdownByDay (an ISO date, in the phone's calendar and time zone).
private func dayKey(_ date: Date) -> String {
    let parts = Calendar(identifier: .gregorian).dateComponents(in: TimeZone.current, from: date)
    return String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
}

private func loadSnapshot() -> WidgetSnapshot? {
    guard let json = UserDefaults(suiteName: appGroup)?.string(forKey: snapshotKey),
          let data = json.data(using: .utf8) else { return nil }
    return try? JSONDecoder().decode(WidgetSnapshot.self, from: data)
}

struct ProgressProvider: TimelineProvider {
    func placeholder(in context: Context) -> ProgressEntry {
        ProgressEntry(date: Date(), snapshot: nil)
    }

    func getSnapshot(in context: Context, completion: @escaping (ProgressEntry) -> Void) {
        completion(ProgressEntry(date: Date(), snapshot: loadSnapshot()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<ProgressEntry>) -> Void) {
        let snapshot = loadSnapshot()
        let calendar = Calendar.current
        let midnight = calendar.startOfDay(for: Date())
        // Now, then one entry at each of the next 7 midnights. The app reloads the timeline whenever it changes.
        var entries = [ProgressEntry(date: Date(), snapshot: snapshot)]
        for offset in 1...7 {
            if let day = calendar.date(byAdding: .day, value: offset, to: midnight) {
                entries.append(ProgressEntry(date: day, snapshot: snapshot))
            }
        }
        completion(Timeline(entries: entries, policy: .atEnd))
    }
}

// Same colours as the Android widget (ProgressWidget.kt): the app's sign blue, and an orange car like the app icon's sunset.
private func roadAccent(_ scheme: ColorScheme) -> Color {
    scheme == .dark ? Color(red: 0.62, green: 0.76, blue: 1.0) : Color(red: 0.086, green: 0.322, blue: 0.659)
}

private func carPaint(_ scheme: ColorScheme) -> Color {
    scheme == .dark ? Color(red: 1.0, green: 0.663, blue: 0.302) : Color(red: 0.91, green: 0.349, blue: 0.047)
}

/// Side view of a car facing right; the same drawing as the Android widget's ic_widget_car.xml (a 24 x 24 grid).
/// Fill it with eoFill so the windows stay open.
struct CarShape: Shape {
    func path(in rect: CGRect) -> Path {
        let s = min(rect.width, rect.height) / 24
        let ox = rect.minX + (rect.width - 24 * s) / 2
        let oy = rect.minY + (rect.height - 24 * s) / 2
        func p(_ x: CGFloat, _ y: CGFloat) -> CGPoint { CGPoint(x: ox + x * s, y: oy + y * s) }
        var path = Path()
        // Body, with the wheel arches as upward half circles (radius 3.1).
        path.move(to: p(3, 10.2))
        path.addLine(to: p(5.6, 10))
        path.addLine(to: p(7.7, 6.1))
        path.addCurve(to: p(9.2, 5.2), control1: p(8, 5.5), control2: p(8.6, 5.2))
        path.addLine(to: p(14.9, 5.2))
        path.addCurve(to: p(16.4, 6), control1: p(15.5, 5.2), control2: p(16, 5.5))
        path.addLine(to: p(19.2, 10))
        path.addLine(to: p(21.1, 10.5))
        path.addCurve(to: p(23, 12.9), control1: p(22.2, 10.8), control2: p(23, 11.8))
        path.addLine(to: p(23, 15.6))
        path.addCurve(to: p(22, 16.6), control1: p(23, 16.2), control2: p(22.6, 16.6))
        path.addLine(to: p(21.1, 16.6))
        path.addCurve(to: p(18, 13.5), control1: p(21.1, 14.888), control2: p(19.712, 13.5))
        path.addCurve(to: p(14.9, 16.6), control1: p(16.288, 13.5), control2: p(14.9, 14.888))
        path.addLine(to: p(9.1, 16.6))
        path.addCurve(to: p(6, 13.5), control1: p(9.1, 14.888), control2: p(7.712, 13.5))
        path.addCurve(to: p(2.9, 16.6), control1: p(4.288, 13.5), control2: p(2.9, 14.888))
        path.addLine(to: p(2, 16.6))
        path.addCurve(to: p(1, 15.6), control1: p(1.4, 16.6), control2: p(1, 16.2))
        path.addLine(to: p(1, 12.2))
        path.addCurve(to: p(3, 10.2), control1: p(1, 11.1), control2: p(1.9, 10.3))
        path.closeSubpath()
        // Windows (cut out by eoFill).
        path.move(to: p(8.1, 9.8))
        path.addLine(to: p(9.5, 7.2))
        path.addCurve(to: p(10.2, 6.8), control1: p(9.6, 6.9), control2: p(9.9, 6.8))
        path.addLine(to: p(11.6, 6.8))
        path.addLine(to: p(11.6, 9.8))
        path.closeSubpath()
        path.move(to: p(13.1, 6.8))
        path.addLine(to: p(14.6, 6.8))
        path.addCurve(to: p(15.3, 7.2), control1: p(14.9, 6.8), control2: p(15.1, 6.9))
        path.addLine(to: p(17, 9.8))
        path.addLine(to: p(13.1, 9.8))
        path.closeSubpath()
        // Wheels: inside the arches, so they never overlap the body.
        path.addEllipse(in: CGRect(x: ox + 3.8 * s, y: oy + 14.7 * s, width: 4.4 * s, height: 4.4 * s))
        path.addEllipse(in: CGRect(x: ox + 15.8 * s, y: oy + 14.7 * s, width: 4.4 * s, height: 4.4 * s))
        return path
    }
}

/// The readiness bar as a road; the car has driven as far along it as the member is ready.
struct RoadView: View {
    let percent: Int
    @Environment(\.colorScheme) private var scheme

    private let car: CGFloat = 24
    private let road: CGFloat = 6

    var body: some View {
        let fraction = CGFloat(min(max(percent, 0), 100)) / 100
        GeometryReader { geo in
            ZStack(alignment: .bottomLeading) {
                Capsule()
                    .fill(Color.primary.opacity(scheme == .dark ? 0.25 : 0.14))
                    .frame(height: road)
                Capsule()
                    .fill(roadAccent(scheme))
                    .frame(width: max(road, geo.size.width * fraction), height: road)
                    .opacity(fraction > 0 ? 1 : 0)
                    .accentable()
                CarShape()
                    .fill(carPaint(scheme), style: FillStyle(eoFill: true))
                    .frame(width: car, height: car)
                    .offset(x: max(0, geo.size.width - car) * fraction)
                    .accentable()
            }
        }
        .frame(height: car)
    }
}

extension View {
    /// Tinted and clear (glass) home screens colour these views with the accent, iOS 16 and later.
    @ViewBuilder
    func accentable() -> some View {
        if #available(iOS 16.0, *) {
            self.widgetAccentable()
        } else {
            self
        }
    }
}

/// Glanceable first: one big number, the road, the countdown. The medium size adds country, language and answered.
struct ProgressWidgetView: View {
    let entry: ProgressEntry
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        if let snapshot = entry.snapshot {
            if family == .systemSmall {
                small(snapshot)
            } else {
                medium(snapshot)
            }
        } else {
            // Before the app has been opened once there is nothing to show yet.
            VStack(spacing: 8) {
                CarShape()
                    .fill(carPaint(scheme), style: FillStyle(eoFill: true))
                    .frame(width: 40, height: 40)
                    .accentable()
                Text("Drive Theory")
                    .font(.headline)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }

    private func small(_ snapshot: WidgetSnapshot) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(snapshot.title)
                .font(.caption2)
                .fontWeight(.medium)
                .foregroundStyle(.secondary)
                .lineLimit(1)
            readiness(snapshot)
            RoadView(percent: snapshot.readinessPercent)
            Text(entry.countdown)
                .font(.caption)
                .fontWeight(.bold)
                .foregroundStyle(roadAccent(scheme))
                .lineLimit(2)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    }

    private func medium(_ snapshot: WidgetSnapshot) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(snapshot.title)
                .font(.caption)
                .fontWeight(.medium)
                .foregroundStyle(.secondary)
                .lineLimit(1)
            HStack(alignment: .center, spacing: 8) {
                readiness(snapshot)
                Spacer(minLength: 8)
                VStack(alignment: .trailing, spacing: 2) {
                    Text(entry.countdown)
                        .font(.footnote)
                        .fontWeight(.bold)
                        .foregroundStyle(roadAccent(scheme))
                        .multilineTextAlignment(.trailing)
                        .lineLimit(2)
                    if !snapshot.progress.isEmpty {
                        Text(snapshot.progress)
                            .font(.caption)
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
                    }
                }
            }
            RoadView(percent: snapshot.readinessPercent)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
    }

    private func readiness(_ snapshot: WidgetSnapshot) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 4) {
            Text("\(snapshot.readinessPercent)%")
                .font(.system(size: 32, weight: .bold, design: .rounded))
                .accentable()
            Text(snapshot.readinessLabel)
                .font(.subheadline)
                .foregroundStyle(.secondary)
        }
    }
}

/// Full-colour home screens: a soft gradient. Clear and tinted home screens (iOS 18 and later) swap this background for
/// the system's see-through glass, which is the only way iOS lets a widget be transparent.
struct WidgetBackdrop: View {
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        LinearGradient(
            colors: scheme == .dark
                ? [Color(red: 0.11, green: 0.13, blue: 0.2), Color(red: 0.06, green: 0.09, blue: 0.14)]
                : [Color.white, Color(red: 0.92, green: 0.95, blue: 0.99)],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
    }
}

@main
struct ProgressWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "ProgressWidget", provider: ProgressProvider()) { entry in
            if #available(iOS 17.0, *) {
                ProgressWidgetView(entry: entry)
                    .containerBackground(for: .widget) { WidgetBackdrop() }
            } else {
                ProgressWidgetView(entry: entry)
                    .padding()
                    .background(WidgetBackdrop())
            }
        }
        .configurationDisplayName("Drive Theory")
        .description("Your progress and the countdown to your test.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
