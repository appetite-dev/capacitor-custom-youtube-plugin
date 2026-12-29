// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "SeYoutubePlayer",
    platforms: [.iOS(.v16)],
    products: [
        .library(
            name: "SeYoutubePlayer",
            targets: ["YoutubePlayerPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor.git", from: "9.0.0"),
        .package(url: "https://github.com/youtube/youtube-ios-player-helper.git", from: "1.0.4")
    ],
    targets: [
        .target(
            name: "YoutubePlayerPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor"),
                .product(name: "YouTubeiOSPlayerHelper", package: "youtube-ios-player-helper")
            ],
            path: "ios/Sources/YoutubePlayerPlugin"),
        .testTarget(
            name: "YoutubePlayerPluginTests",
            dependencies: ["YoutubePlayerPlugin"],
            path: "ios/Tests/YoutubePlayerPluginTests")
    ]
)