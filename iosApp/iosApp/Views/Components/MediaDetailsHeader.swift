//
//  MediaDetailsHeader.swift
//  iosApp
//
//  Created by Owen LeJeune on 2025-12-29.
//

import Shared
import SwiftUI

struct ViewHeightKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) {
        let next = nextValue()
        if next > 0 {
            value = next
        }
    }
}

struct MediaDetailsHeader: View {
    let item: ArrMedia
    let type: InstanceType

    @Environment(\.colorScheme) var colorScheme
    @Environment(\.openURL) private var openURL
    @State private var infoHeight: CGFloat = 0

    private var infoString: String {
        var result = ""
        if let year = item.year {
            result += "\(year)"
        }
        if !item.runtimeString.isEmpty {
            result += (result.isEmpty ? "" : " • ") + item.runtimeString
        }
        if let certification = item.certification {
            result += (result.isEmpty ? "" : " • ") + certification
        }
        return result
    }

    var body: some View {
        ZStack(alignment: .bottom) {
            MediaHeaderBanner(
                bannerUrl: URL(string: item.getBanner()?.remoteUrl ?? ""),
                height: 350,
                gradientHeight: infoHeight > 0 ? infoHeight + 24 : 150
            )

            HStack(alignment: .bottom, spacing: 24) {
                PosterItem(item: item, aspectRatio: type.aspectRatio)
                    .frame(width: 150)

                VStack(alignment: .leading, spacing: 8) {
                    ClearLogoView(item: item)

                    VStack(alignment: .leading, spacing: 4) {
                        let ratings = item.toRatingItems()
                        if !ratings.isEmpty {
                            FlowLayout(spacing: 12) {
                                ForEach(ratings, id: \.self) { rating in
                                    VStack(alignment: .leading, spacing: 2) {
                                        HStack(spacing: 4) {
                                            if let icon = rating.icon {
                                                Image(resource: icon)
                                                    .resizable()
                                                    .frame(width: 16, height: 16)
                                            } else {
                                                Image(systemName: "star.fill")
                                                    .foregroundColor(.arrOrange)
                                                    .font(.system(size: 16))
                                            }
                                            if let source = rating.source {
                                                Text(source)
                                                    .font(.system(size: 12, weight: .semibold))
                                                    .foregroundStyle(.secondary)
                                            }
                                            Text(rating.score)
                                                .font(.system(size: 16, weight: .bold))
                                                .fixedSize(horizontal: true, vertical: false)
                                        }
                                        if let voteCount = rating.voteCount {
                                            Text(String(format: MR.strings().rating_votes_count.localized(), voteCount.intValue))
                                                .font(.system(size: 11))
                                                .foregroundStyle(.secondary)
                                        }
                                        if let sourceUpdatedAt = rating.sourceUpdatedAt {
                                            Text(String(format: MR.strings().rating_source_updated_on.localized(), sourceUpdatedAt))
                                                .font(.system(size: 11))
                                                .foregroundStyle(.secondary)
                                        } else if let fetchedAt = rating.fetchedAt {
                                            Text(String(format: MR.strings().rating_checked_on.localized(), fetchedAt))
                                                .font(.system(size: 11))
                                                .foregroundStyle(.secondary)
                                        }
                                    }
                                    .contentShape(Rectangle())
                                    .onTapGesture {
                                        if let url = rating.url.flatMap(URL.init(string:)) {
                                            openURL(url)
                                        }
                                    }
                                }
                            }
                        }

                        if !(item is Arrtist) && !(item is Author) {
                            if !infoString.isEmpty {
                                Text(infoString)
                                    .font(.system(size: 16))
                            }

                            if let releasedBy = item.releasedBy {
                                Text(releasedBy)
                                    .font(.system(size: 14))
                            }
                        }

                        Text(item.genres.joined(separator: " • "))
                            .font(.system(size: 14))
                            .foregroundColor(.secondary)
                            .lineLimit(2)
                    }
                }
                .background(GeometryReader { geometry in
                    Color.clear.preference(key: ViewHeightKey.self, value: geometry.size.height)
                })
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.horizontal, 12)
            .padding(.bottom, 12)
        }
        .frame(height: 350)
        .onPreferenceChange(ViewHeightKey.self) { height in
            self.infoHeight = height
        }
    }
}

struct RequestMediaDetailsHeader: View {
    let item: RequestMediaDetails
    @State private var infoHeight: CGFloat = 0

    var body: some View {
        ZStack(alignment: .bottom) {
            MediaHeaderBanner(
                bannerUrl: URL(string: item.fullBackdropPath ?? ""),
                height: 350,
                gradientHeight: infoHeight > 0 ? infoHeight + 24 : 150
            )

            HStack(alignment: .bottom, spacing: 24) {
                GenericPosterItem(posterUrl: item.fullPosterPath)
                    .frame(width: 150)

                VStack(alignment: .leading, spacing: 4) {
                    Text(infoString)
                        .font(.system(size: 16))
                        .padding(.top, 6)

                    Text(item.genres.map { $0.name }.joined(separator: " • "))
                        .font(.system(size: 14))
                        .foregroundColor(.secondary)
                        .lineSpacing(2)
                }
                .background(GeometryReader { geometry in
                    Color.clear.preference(key: ViewHeightKey.self, value: geometry.size.height)
                })
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.horizontal, 12)
            .padding(.bottom, 12)
        }
        .frame(height: 350)
        .onPreferenceChange(ViewHeightKey.self) { height in
            self.infoHeight = height
        }
    }

    private var infoString: String {
        var items: [String] = []
        if let displayDate = item.displayDate {
            items.append(displayDate.format(pattern: "MMM d, yyyy"))
        }
        if let movie = item as? MovieDetails, let runtime = movie.runtime {
            items.append(Int(truncating: runtime).formatAsRuntime())
        }
        if let tv = item as? TvDetails {
            let count = tv.numberOfSeasons > 0 ? Int(tv.numberOfSeasons) : tv.seasons.filter { $0.seasonNumber != 0 }.count
            items.append(MR.plurals().seasons.localized(Int32(count)))
        }
        if let certification = item.getCertification(localeCode: Locale.current.region?.identifier ?? "") {
            items.append(certification)
        }
        return items.joined(separator: " • ")
    }
}
