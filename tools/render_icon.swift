// Renders the icon scene written by tools/make_app_icon.py to an opaque PNG (the App Store rejects icons with alpha).
//   xcrun swift tools/render_icon.swift scene.json out.png
import CoreGraphics
import Foundation
import ImageIO
import UniformTypeIdentifiers

struct Fill: Decodable {
    let solid: String?
    let linear: [Double]?
    let radial: [Double]?
    let stops: [[Stop]]?
}

enum Stop: Decodable {
    case offset(Double)
    case color(String)
    init(from decoder: Decoder) throws {
        let c = try decoder.singleValueContainer()
        if let d = try? c.decode(Double.self) { self = .offset(d) } else { self = .color(try c.decode(String.self)) }
    }
}

enum Op: Decodable {
    case word(String)
    case number(Double)
    init(from decoder: Decoder) throws {
        let c = try decoder.singleValueContainer()
        if let d = try? c.decode(Double.self) { self = .number(d) } else { self = .word(try c.decode(String.self)) }
    }
    var value: Double { if case .number(let d) = self { return d }; return 0 }
}

struct Shape: Decodable { let ops: [[Op]]; let fill: Fill }
struct Scene: Decodable { let crop: [Double]; let size: Int; let shapes: [Shape] }

func color(_ hex: String) -> CGColor {
    let v = UInt32(hex, radix: 16)!
    let a = CGFloat((v >> 24) & 0xFF) / 255, r = CGFloat((v >> 16) & 0xFF) / 255
    let g = CGFloat((v >> 8) & 0xFF) / 255, b = CGFloat(v & 0xFF) / 255
    return CGColor(srgbRed: r, green: g, blue: b, alpha: a)
}

func path(_ ops: [[Op]]) -> CGPath {
    let p = CGMutablePath()
    for op in ops {
        guard case .word(let w) = op[0] else { continue }
        let n = op.dropFirst().map { $0.value }
        switch w {
        case "M": p.move(to: CGPoint(x: n[0], y: n[1]))
        case "L": p.addLine(to: CGPoint(x: n[0], y: n[1]))
        case "C": p.addCurve(to: CGPoint(x: n[4], y: n[5]), control1: CGPoint(x: n[0], y: n[1]), control2: CGPoint(x: n[2], y: n[3]))
        case "A":  // half circle of radius n[0] from the current point to (n[1], n[2])
            let start = p.currentPoint, end = CGPoint(x: n[1], y: n[2])
            let centre = CGPoint(x: (start.x + end.x) / 2, y: (start.y + end.y) / 2)
            let a0 = atan2(start.y - centre.y, start.x - centre.x), a1 = atan2(end.y - centre.y, end.x - centre.x)
            p.addArc(center: centre, radius: n[0], startAngle: a0, endAngle: a1, clockwise: false)
        case "Z": p.closeSubpath()
        default: fatalError("unknown op \(w)")
        }
    }
    return p
}

let args = CommandLine.arguments
let scene = try JSONDecoder().decode(Scene.self, from: Data(contentsOf: URL(fileURLWithPath: args[1])))
let size = scene.size
let ctx = CGContext(data: nil, width: size, height: size, bitsPerComponent: 8, bytesPerRow: 0,
                    space: CGColorSpace(name: CGColorSpace.sRGB)!, bitmapInfo: CGImageAlphaInfo.noneSkipLast.rawValue)!
let scale = Double(size) / (scene.crop[1] - scene.crop[0])
// Scene units have y pointing down, like the Android vectors.
ctx.translateBy(x: 0, y: CGFloat(size))
ctx.scaleBy(x: scale, y: -scale)
ctx.translateBy(x: -scene.crop[0], y: -scene.crop[0])

for shape in scene.shapes {
    let p = path(shape.ops)
    if let solid = shape.fill.solid {
        ctx.addPath(p); ctx.setFillColor(color(solid)); ctx.fillPath()
        continue
    }
    var locations: [CGFloat] = [], colors: [CGColor] = []
    for stop in shape.fill.stops ?? [] {
        if case .offset(let o) = stop[0], case .color(let c) = stop[1] { locations.append(o); colors.append(color(c)) }
    }
    let gradient = CGGradient(colorsSpace: CGColorSpace(name: CGColorSpace.sRGB)!, colors: colors as CFArray, locations: locations)!
    ctx.saveGState()
    ctx.addPath(p); ctx.clip()
    if let l = shape.fill.linear {
        ctx.drawLinearGradient(gradient, start: CGPoint(x: l[0], y: l[1]), end: CGPoint(x: l[2], y: l[3]),
                               options: [.drawsBeforeStartLocation, .drawsAfterEndLocation])
    } else if let r = shape.fill.radial {
        ctx.drawRadialGradient(gradient, startCenter: CGPoint(x: r[0], y: r[1]), startRadius: 0,
                               endCenter: CGPoint(x: r[0], y: r[1]), endRadius: r[2], options: [.drawsAfterEndLocation])
    }
    ctx.restoreGState()
}

let image = ctx.makeImage()!
let dest = CGImageDestinationCreateWithURL(URL(fileURLWithPath: args[2]) as CFURL, UTType.png.identifier as CFString, 1, nil)!
CGImageDestinationAddImage(dest, image, nil)
guard CGImageDestinationFinalize(dest) else { fatalError("could not write \(args[2])") }
