package com.example.data

import com.example.R

object ChannelCatalog {

    val defaultChannels: List<TvChannel> = listOf(
        // === স্থানীয়: ঝিনাইগাতী ও শেরপুর ===
        TvChannel(
            id = "jtv_main",
            number = "01",
            name = "ঝিনাইগাতী টিভি এইচডি",
            shortCode = "JTV",
            regionLabel = "ঝিনাইগাতী, শেরপুর",
            category = ChannelCategory.LOCAL,
            secondaryTag = "কমিউনিটি লাইভ",
            streamUrl = "https://deshitv.deshitv24.net/live/myStream/playlist.m3u8",
            backupStreamUrl = "https://ekusheyserver.com/etvlivesn.m3u8",
            language = "বাংলা / আঞ্চলিক",
            resolutionLabel = "720p",
            description = "ঝিনাইগাতী উপজেলার প্রধান লাইভ চ্যানেল—গারো পাহাড়ের ঐতিহ্য, স্থানীয় বাজারদর, কৃষি, নাগরিক সংবাদ ও শেরপুর জেলার সর্বশেষ আয়োজন।",
            currentShow = "ঝিনাইগাতী সংবাদ ও গারো পাহাড় লাইভ",
            poster = PosterArtwork.JHENAIGATI_HILLS,
            accentHex = 0xFF10B981,
            isFeatured = true,
            viewerCountHint = "ফ্রি HD"
        ),
        TvChannel(
            id = "jtv_culture",
            number = "02",
            name = "গারো পাহাড় লোকসংস্কৃতি",
            shortCode = "GHF",
            regionLabel = "গজনী • মধুটিলা",
            category = ChannelCategory.CULTURE,
            secondaryTag = "ঐতিহ্য ও সংগীত",
            streamUrl = "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI2/anandatv.stream/live-orgin/anandatv.stream/playlist.m3u8",
            backupStreamUrl = "https://media-tyo.hls.nhkworld.jp/hls/w/live/master.m3u8",
            language = "বাংলা / গারো",
            resolutionLabel = "720p",
            description = "ময়মনসিংহ-শেরপুরের লোকগান, গারো সম্প্রদায়ের উৎসব, বাঁশ-বেতের শিল্প এবং গজনী অবকাশ ও মধুটিলা ইকোপার্কের ভ্রমণ আয়োজন।",
            currentShow = "সন্ধ্যার লোকগানের আসর ও ঐতিহ্যের গল্প",
            poster = PosterArtwork.CULTURAL_STAGE,
            accentHex = 0xFFF59E0B,
            viewerCountHint = "সংস্কৃতি"
        ),
        TvChannel(
            id = "jtv_sherpur_info",
            number = "03",
            name = "শেরপুর জেলা ডেস্ক",
            shortCode = "SDD",
            regionLabel = "ময়মনসিংহ বিভাগ",
            category = ChannelCategory.LOCAL,
            secondaryTag = "নাগরিক ও কৃষি",
            streamUrl = "https://stream.shariarsuvo.com/hls6/rajdhaniweb.m3u8",
            backupStreamUrl = "https://ekusheyserver.com/etvlivesn.m3u8",
            language = "বাংলা",
            resolutionLabel = "720p",
            description = "ঝিনাইগাতী, নালিতাবাড়ী, শ্রীবরদী, নকলা ও শেরপুর সদরের আবহাওয়া সতর্কতা, ফসলের বাজারদর এবং সড়কের সর্বশেষ তথ্য।",
            currentShow = "জেলা বুলেটিন ও হাট-বাজার প্রতিবেদন",
            poster = PosterArtwork.JHENAIGATI_HILLS,
            accentHex = 0xFF059669,
            viewerCountHint = "আঞ্চলিক"
        ),

        // === বাংলাদেশ জাতীয় ===
        TvChannel(
            id = "bd_somoy",
            number = "10",
            name = "একুশে টিভি সংবাদ",
            shortCode = "ETV",
            regionLabel = "ঢাকা, বাংলাদেশ",
            category = ChannelCategory.NATIONAL,
            secondaryTag = "২৪/৭ সংবাদ",
            streamUrl = "https://ekusheyserver.com/etvlivesn.m3u8",
            backupStreamUrl = "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI2/nantv.stream/live-orgin/nantv.stream/playlist.m3u8",
            language = "বাংলা",
            resolutionLabel = "HD",
            description = "বাংলাদেশের জনপ্রিয় ২৪ ঘণ্টার সংবাদ ও সমসাময়িক আয়োজন—জাতীয় রাজনীতি, অর্থনীতি, খেলাধুলা ও জেলার সরাসরি খবর।",
            currentShow = "প্রধান জাতীয় সংবাদ ঘণ্টা",
            poster = PosterArtwork.DHAKA_SKYLINE,
            accentHex = 0xFFEF4444,
            isFeatured = true,
            viewerCountHint = "২৪/৭ সংবাদ"
        ),
        TvChannel(
            id = "bd_btv_world",
            number = "11",
            name = "মাই টিভি বাংলাদেশ",
            shortCode = "MYTV",
            regionLabel = "ঢাকা, বাংলাদেশ",
            category = ChannelCategory.NATIONAL,
            secondaryTag = "পাবলিক টিভি",
            streamUrl = "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI2/mytv-up-off.stream/live-orgin/mytv-up-off.stream/playlist.m3u8",
            backupStreamUrl = "https://deshitv.deshitv24.net/live/myStream/playlist.m3u8",
            language = "বাংলা",
            resolutionLabel = "HD",
            description = "সংবাদ, নাটক, কৃষি ও বিনোদনসহ বাংলাদেশি লাইভ সম্প্রচার। আরও চ্যানেলের জন্য বাংলাদেশ তালিকা সিঙ্ক করুন।",
            currentShow = "জাতীয় সংক্ষিপ্তসার ও উন্নয়ন প্রতিবেদন",
            poster = PosterArtwork.DHAKA_SKYLINE,
            accentHex = 0xFF14B8A6,
            viewerCountHint = "পাবলিক"
        ),
        TvChannel(
            id = "bd_ekattor_desk",
            number = "12",
            name = "এনএএন টিভি সংবাদ",
            shortCode = "NAN",
            regionLabel = "ঢাকা, বাংলাদেশ",
            category = ChannelCategory.NEWS,
            secondaryTag = "ব্রেকিং লাইভ",
            streamUrl = "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI2/nantv.stream/live-orgin/nantv.stream/playlist.m3u8",
            backupStreamUrl = "https://ekusheyserver.com/etvlivesn.m3u8",
            language = "বাংলা",
            resolutionLabel = "HD",
            description = "সর্বক্ষণিক জাতীয় শিরোনাম, আবহাওয়া ও সন্ধ্যার টক শো। আপনার ISP বা BDIX লিংক যেকোনো সময় যোগ করুন।",
            currentShow = "শিরোনাম ও বিশ্লেষণ লাইভ",
            poster = PosterArtwork.DHAKA_SKYLINE,
            accentHex = 0xFF38BDF8,
            viewerCountHint = "সংবাদ"
        ),
        TvChannel(
            id = "bd_culture_fest",
            number = "13",
            name = "চ্যানেল এস সংস্কৃতি",
            shortCode = "CHS",
            regionLabel = "বাংলাদেশ",
            category = ChannelCategory.CULTURE,
            secondaryTag = "সংগীত ও নাটক",
            streamUrl = "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI2/channels.stream/live-orgin/channels.stream/playlist.m3u8",
            backupStreamUrl = "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI2/anandatv.stream/live-orgin/anandatv.stream/playlist.m3u8",
            language = "বাংলা",
            resolutionLabel = "720p",
            description = "বাংলা সংস্কৃতি, সংগীত আসর, টক শো ও দেশব্যাপী সামাজিক আয়োজনের সরাসরি সম্প্রচার।",
            currentShow = "সাংস্কৃতিক আসর ও লোকসুর",
            poster = PosterArtwork.CULTURAL_STAGE,
            accentHex = 0xFFD97706,
            viewerCountHint = "সংস্কৃতি"
        ),

        // === আন্তর্জাতিক সম্প্রচার ===
        TvChannel(
            id = "int_aje",
            number = "20",
            name = "আল জাজিরা",
            shortCode = "AJE",
            regionLabel = "দোহা • আন্তর্জাতিক",
            category = ChannelCategory.INTERNATIONAL,
            secondaryTag = "বিশ্ব সংবাদ",
            streamUrl = "https://live-hls-apps-aje-fa.getaj.net/AJE/index.m3u8",
            backupStreamUrl = "https://d2e1asnsl7br7b.cloudfront.net/7782e205e72f43aeb4a48ec97f66ebbe/index.m3u8",
            language = "ইংরেজি",
            resolutionLabel = "1080p",
            description = "দক্ষিণ এশিয়াসহ বিশ্ব সংবাদ ও অনুসন্ধানী প্রামাণ্যচিত্রের সরাসরি সম্প্রচার (বাংলা অডিও ট্র্যাক থাকলে স্বয়ংক্রিয়ভাবে নির্বাচিত হবে)।",
            currentShow = "নিউজআওয়ার ও বিশ্ব সংবাদদাতা",
            poster = PosterArtwork.GLOBAL_STUDIO,
            accentHex = 0xFFF59E0B,
            isFeatured = true,
            viewerCountHint = "বিশ্ব HD"
        ),
        TvChannel(
            id = "int_dw",
            number = "21",
            name = "ডিডব্লিউ নিউজ",
            shortCode = "DW",
            regionLabel = "বার্লিন • ইউরোপ",
            category = ChannelCategory.INTERNATIONAL,
            secondaryTag = "বিশ্ব রাজনীতি",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/master.m3u8",
            backupStreamUrl = "https://live-hls-apps-aje-fa.getaj.net/AJE/index.m3u8",
            language = "বাংলা / ইংরেজি",
            resolutionLabel = "1080p",
            description = "ডয়চে ভেলে আন্তর্জাতিক সংবাদ, বিজ্ঞান, জলবায়ু প্রতিবেদন ও এশিয়ার অর্থনৈতিক বিশ্লেষণ।",
            currentShow = "বিশ্ব সংবাদ ও বিশ্লেষণ",
            poster = PosterArtwork.GLOBAL_STUDIO,
            accentHex = 0xFF38BDF8,
            viewerCountHint = "ফ্রি HD"
        ),
        TvChannel(
            id = "int_f24",
            number = "22",
            name = "ফ্রান্স ২৪",
            shortCode = "F24",
            regionLabel = "প্যারিস • আন্তর্জাতিক",
            category = ChannelCategory.INTERNATIONAL,
            secondaryTag = "বিশ্ব সংবাদ",
            streamUrl = "https://live.france24.com/hls/live/2037218/F24_EN_HI_HLS/master_5000.m3u8",
            backupStreamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/master.m3u8",
            language = "ইংরেজি",
            resolutionLabel = "1080p",
            description = "প্যারিস নিউজরুম থেকে ২৪ ঘণ্টা সরাসরি আন্তর্জাতিক সংবাদ, সংস্কৃতি, ব্যবসা ও খেলাধুলা।",
            currentShow = "ফ্রান্স ২৪ লাইভ বুলেটিন",
            poster = PosterArtwork.GLOBAL_STUDIO,
            accentHex = 0xFF2563EB,
            viewerCountHint = "ফ্রি HD"
        ),
        TvChannel(
            id = "int_nhk",
            number = "23",
            name = "এনএইচকে ওয়ার্ল্ড-জাপান",
            shortCode = "NHK",
            regionLabel = "টোকিও • এশিয়া",
            category = ChannelCategory.INTERNATIONAL,
            secondaryTag = "এশিয়া ও প্রযুক্তি",
            streamUrl = "https://media-tyo.hls.nhkworld.jp/hls/w/live/master.m3u8",
            backupStreamUrl = "https://d2e1asnsl7br7b.cloudfront.net/7782e205e72f43aeb4a48ec97f66ebbe/index.m3u8",
            language = "ইংরেজি",
            resolutionLabel = "1080p",
            description = "জাপানের আন্তর্জাতিক চ্যানেল—এশিয়া-প্যাসিফিক সংবাদ, প্রযুক্তি, প্রামাণ্যচিত্র ও ভ্রমণ অনুষ্ঠান।",
            currentShow = "নিউজলাইন ও এশিয়া ইনসাইটস",
            poster = PosterArtwork.GLOBAL_STUDIO,
            accentHex = 0xFF10B981,
            viewerCountHint = "এশিয়া HD"
        )
    )

    val programSchedule: List<ProgramItem> = listOf(
        ProgramItem(
            id = "p_01",
            channelId = "jtv_main",
            channelName = "ঝিনাইগাতী টিভি এইচডি",
            category = ChannelCategory.LOCAL,
            title = "গারো পাহাড়ের ভোর ও আবহাওয়া",
            subtitle = "সকালের কুয়াশা সতর্কতা, স্কুল যাতায়াত ও শেরপুরের বৃষ্টির পূর্বাভাস",
            startHourBst = 6,
            startMinuteBst = 0,
            durationMinutes = 120,
            language = "বাংলা"
        ),
        ProgramItem(
            id = "p_02",
            channelId = "jtv_sherpur_info",
            channelName = "শেরপুর জেলা ডেস্ক",
            category = ChannelCategory.LOCAL,
            title = "কৃষি ও হাট-বাজার লাইভ",
            subtitle = "ঝিনাইগাতী হাটে ধান, পাট ও শাকসবজির পাইকারি বাজারদর",
            startHourBst = 8,
            startMinuteBst = 0,
            durationMinutes = 120,
            language = "বাংলা"
        ),
        ProgramItem(
            id = "p_03",
            channelId = "bd_somoy",
            channelName = "একুশে টিভি সংবাদ",
            category = ChannelCategory.NATIONAL,
            title = "দুপুরের জাতীয় সংবাদ",
            subtitle = "ঢাকা থেকে সংসদ, অর্থনীতি ও জেলা প্রতিনিধির সরাসরি তথ্য",
            startHourBst = 10,
            startMinuteBst = 0,
            durationMinutes = 180,
            language = "বাংলা"
        ),
        ProgramItem(
            id = "p_04",
            channelId = "int_nhk",
            channelName = "এনএইচকে ওয়ার্ল্ড-জাপান",
            category = ChannelCategory.INTERNATIONAL,
            title = "নিউজলাইন ও এশিয়া টেক",
            subtitle = "টোকিও থেকে এশিয়া-প্যাসিফিকের বিজ্ঞান ও বাণিজ্য সংবাদ",
            startHourBst = 13,
            startMinuteBst = 0,
            durationMinutes = 120,
            language = "ইংরেজি"
        ),
        ProgramItem(
            id = "p_05",
            channelId = "jtv_main",
            channelName = "ঝিনাইগাতী টিভি এইচডি",
            category = ChannelCategory.LOCAL,
            title = "ঝিনাইগাতী বিকালের আয়োজন",
            subtitle = "কমিউনিটি উদ্যোগ, যুব খেলাধুলা ও ইউনিয়ন পরিষদের ঘোষণা",
            startHourBst = 15,
            startMinuteBst = 0,
            durationMinutes = 180,
            language = "বাংলা"
        ),
        ProgramItem(
            id = "p_06",
            channelId = "jtv_culture",
            channelName = "গারো পাহাড় লোকসংস্কৃতি",
            category = ChannelCategory.CULTURE,
            title = "সন্ধ্যার লোকগানের আসর",
            subtitle = "বাঁশের বাঁশি, দোতারা ও গারো সুরে বিশেষ সাংস্কৃতিক অনুষ্ঠান",
            startHourBst = 18,
            startMinuteBst = 0,
            durationMinutes = 120,
            language = "বাংলা / গারো"
        ),
        ProgramItem(
            id = "p_07",
            channelId = "bd_somoy",
            channelName = "একুশে টিভি সংবাদ",
            category = ChannelCategory.NATIONAL,
            title = "প্রাইম টাইম বাংলাদেশ সংবাদ",
            subtitle = "দিনের গুরুত্বপূর্ণ জাতীয় ও আন্তর্জাতিক খবরের বিস্তারিত",
            startHourBst = 20,
            startMinuteBst = 0,
            durationMinutes = 120,
            language = "বাংলা"
        ),
        ProgramItem(
            id = "p_08",
            channelId = "int_aje",
            channelName = "আল জাজিরা",
            category = ChannelCategory.INTERNATIONAL,
            title = "গ্লোবাল নিউজআওয়ার",
            subtitle = "দক্ষিণ এশিয়া ডেস্ক ও অনুসন্ধানী বিশ্ব সংবাদ",
            startHourBst = 22,
            startMinuteBst = 0,
            durationMinutes = 120,
            language = "ইংরেজি"
        ),
        ProgramItem(
            id = "p_09",
            channelId = "int_dw",
            channelName = "ডিডব্লিউ নিউজ",
            category = ChannelCategory.INTERNATIONAL,
            title = "নাইটলাইন বিশ্ব ও জলবায়ু",
            subtitle = "বার্লিন ও ব্রাসেলস থেকে রাতের আন্তর্জাতিক বুলেটিন",
            startHourBst = 0,
            startMinuteBst = 0,
            durationMinutes = 360,
            language = "বাংলা / ইংরেজি"
        )
    )

    val localBulletins: List<LocalBulletin> = listOf(
        LocalBulletin(
            id = "b_01",
            area = "গজনী অবকাশ",
            headline = "পাহাড়ি পর্যটন পথে সংস্কার কাজ চলছে",
            summary = "গারো পাহাড় ভিউপয়েন্টে আগত দর্শনার্থীদের সকালের দিকে পূর্ব দিকের পাকা পথ ব্যবহার করার পরামর্শ দেওয়া হচ্ছে।",
            tag = "স্থানীয়",
            timeLabel = "আজ • BST"
        ),
        LocalBulletin(
            id = "b_02",
            area = "ঝিনাইগাতী সদর",
            headline = "সন্ধ্যায় কমিউনিটি খেলাধুলা ও লোকসংগীত আসর",
            summary = "আন্তঃইউনিয়ন ফুটবল সেমিফাইনাল ও লোকসংগীত অনুষ্ঠান সরাসরি দেখানো হবে চ্যানেল ০১ ও ০২-এ।",
            tag = "অনুষ্ঠান",
            timeLabel = "বিকাল ৫:০০"
        ),
        LocalBulletin(
            id = "b_03",
            area = "শেরপুর আবহাওয়া",
            headline = "পাহাড়ের পাদদেশে মনোরম কুয়াশাচ্ছন্ন সকাল",
            summary = "নালিতাবাড়ী, শ্রীবরদী ও ঝিনাইগাতী বাজার এলাকায় দিনের বেলায় পরিষ্কার আবহাওয়া থাকার সম্ভাবনা।",
            tag = "আবহাওয়া",
            timeLabel = "সতর্কতা"
        )
    )

    fun posterRes(artwork: PosterArtwork): Int = when (artwork) {
        PosterArtwork.JHENAIGATI_HILLS -> R.drawable.img_hero_jhenaigati
        PosterArtwork.DHAKA_SKYLINE -> R.drawable.img_cat_national
        PosterArtwork.GLOBAL_STUDIO -> R.drawable.img_cat_international
        PosterArtwork.CULTURAL_STAGE -> R.drawable.img_cat_culture
    }

    const val IPT_ORG_BANGLADESH_PLAYLIST = "https://iptv-org.github.io/iptv/countries/bd.m3u"
}
