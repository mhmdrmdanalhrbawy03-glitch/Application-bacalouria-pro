package com.example.data

data class IslamicLesson(
    val id: String,
    val title: String,
    val category: String,
    val readMinutes: Int,
    val summary: String,
    val body: String,
    val keyLesson: String,
    val referenceAyah: String
)

data class BuiltInBookGuide(
    val id: String,
    val title: String,
    val category: String,
    val pagesLabel: String,
    val summary: String,
    val chapters: List<Pair<String, String>>
)

/**
 * Rich built-in Quran library merged seamlessly with Firestore content so every user immediately
 * sees 11 famous reciters, 45+ direct MP3 recitations, 10 courses, 6 offline readable books/guides,
 * 6 interactive exams, 6 gallery scenes, and 16 full-text Islamic lessons & reflections.
 */
object BuiltInQuranContent {

    val teachers: List<Teacher> = listOf(
        Teacher(id = "bi_sheikh_alafasy", name = "الشيخ مشاري راشد العفاسي", specialty = "تلاوة مرتلة — قراءة حفص عن عاصم", bio = "قارئ وإمام المسجد الكبير بالكويت، يتميز بصوت شجي وأداء متقن في الترتيل والمقامات القرآنية.", experienceYears = 25, rating = 5.0, avatarColorHex = "#063B2E", imageKey = "hero", availableNow = true),
        Teacher(id = "bi_sheikh_abdulbasit", name = "الشيخ عبد الباسط عبد الصمد", specialty = "قارئ مصري — مرتل ومجود", bio = "صوت مكة وصاحب المدرسة الفريدة في التلاوة الخاشعة والنفس الطويل والإتقان الفائق لمخارج الحروف.", experienceYears = 38, rating = 5.0, avatarColorHex = "#C89B3C", imageKey = "hall", availableNow = true),
        Teacher(id = "bi_sheikh_husary", name = "الشيخ محمود خليل الحصري", specialty = "المصحف المرتل والمعلم", bio = "شيخ عموم المقارئ المصرية سابقاً، وأول من سجل المصحف المرتل، يُعد مرجعاً لإتقان أحكام التجويد.", experienceYears = 40, rating = 5.0, avatarColorHex = "#128061", imageKey = "science", availableNow = true),
        Teacher(id = "bi_sheikh_minshawi", name = "الشيخ محمد صديق المنشاوي", specialty = "المدرسة الخاشعة في الترتيل", bio = "الصوت الباكي الخاشع الذي يلامس القلوب وتدبر معاني الآيات في كل نفس وتلاوة.", experienceYears = 30, rating = 5.0, avatarColorHex = "#0D5B46", imageKey = "math", availableNow = true),
        Teacher(id = "bi_sheikh_muaiqly", name = "الشيخ ماهر المعيقلي", specialty = "إمام الحرم المكي الشريف", bio = "تلاوات هادئة ومؤثرة من رحاب المسجد الحرام، مثالية للمراجعة والسكينة والتدبر اليومي.", experienceYears = 22, rating = 5.0, avatarColorHex = "#8B6914", imageKey = "tech", availableNow = true),
        Teacher(id = "bi_sheikh_sudais", name = "الشيخ عبد الرحمن السديس", specialty = "إمام وخطيب المسجد الحرام", bio = "من أشهر قراء العالم الإسلامي في صلوات التراويح والتهجد والختمات المهيبة بالمسجد الحرام.", experienceYears = 35, rating = 5.0, avatarColorHex = "#063B2E", imageKey = "hall", availableNow = true),
        Teacher(id = "bi_sheikh_shuraym", name = "الشيخ سعود الشريم", specialty = "إمام الحرم المكي — تلاوة متقنة", bio = "أسلوب فريد يجمع بين الخشوع والقوة ووضوح الوقف والابتداء في تلاوات المسجد الحرام.", experienceYears = 32, rating = 4.9, avatarColorHex = "#1A6B52", imageKey = "hero", availableNow = true),
        Teacher(id = "bi_sheikh_shaatree", name = "الشيخ أبو بكر الشاطري", specialty = "قارئ مرتل — نبرة هادئة متدبرة", bio = "تلاوات مريحة للنفس متقنة النطق والتشكيل، محبوب لدى الدارسين والمحافظين على الورد اليومي.", experienceYears = 24, rating = 4.9, avatarColorHex = "#128061", imageKey = "science", availableNow = true),
        Teacher(id = "bi_sheikh_ajamy", name = "الشيخ أحمد بن علي العجمي", specialty = "تلاوة خاشعة مؤثرة", bio = "صوت عذب مميز في تلاوات السور الطوال وقصار السور يضفي روحانية عميقة على الاستماع.", experienceYears = 26, rating = 4.9, avatarColorHex = "#C89B3C", imageKey = "tech", availableNow = true),
        Teacher(id = "bi_sheikh_rifai", name = "الشيخ هاني الرفاعي", specialty = "تلاوات السكينة والخشوع", bio = "نبرة هادئة عذبة تساعد على الخشوع في التدبر وتهدئة القلب بآيات الذكر الحكيم.", experienceYears = 21, rating = 4.9, avatarColorHex = "#0D5B46", imageKey = "math", availableNow = true),
        Teacher(id = "bi_sheikh_hudhaify", name = "الشيخ علي بن عبد الرحمن الحذيفي", specialty = "إمام وخطيب المسجد النبوي الشريف", bio = "مرجع رفيع في القراءات وإتقان التجويد بالمسجد النبوي الشريف بصوت رصين واضح.", experienceYears = 42, rating = 5.0, avatarColorHex = "#8B6914", imageKey = "hall", availableNow = true)
    )

    val courses: List<Course> = listOf(
        Course(id = "bi_course_tajweed", title = "أساسيات التجويد الميسر", description = "شرح عملي لأحكام النون الساكنة والتنوين والميم الساكنة والقلقلة والمدود بأمثلة من المصحف.", subject = "تجويد", gradeLevel = "مبتدئ", teacherName = "الشيخ محمود خليل الحصري", lessonsCount = 12, durationHours = 6, priceText = "مجاني", featured = true, imageKey = "science"),
        Course(id = "bi_course_juz_amma", title = "خطة حفظ جزء عمّ وتبارك", description = "جدول يومي ذكي للحفظ والمراجعة القريبة والبعيدة مع ربط الآيات بالمعاني لتثبيت الحفظ.", subject = "تحفيظ", gradeLevel = "جميع المستويات", teacherName = "الشيخ مشاري راشد العفاسي", lessonsCount = 18, durationHours = 9, priceText = "مجاني", featured = true, imageKey = "math"),
        Course(id = "bi_course_tafsir_short", title = "تفسير وتدبر قصار السور", description = "فهم معاني السور التي نقرؤها يومياً في الصلاة من الفاتحة حتى الضحى مع لطائف التفسير الميسر والجلالين.", subject = "تفسير", gradeLevel = "متوسط", teacherName = "الشيخ علي الحذيفي", lessonsCount = 14, durationHours = 7, priceText = "مجاني", featured = true, imageKey = "hero"),
        Course(id = "bi_course_makharij", title = "مخارج الحروف والصفات", description = "إتقان النطق العربي الصحيح للآيات والتمييز بين التفخيم والترقيق والحروف المتقاربة.", subject = "تجويد", gradeLevel = "متقدم", teacherName = "الشيخ عبد الباسط عبد الصمد", lessonsCount = 10, durationHours = 5, priceText = "مجاني", imageKey = "hall"),
        Course(id = "bi_course_stories", title = "قصص القرآن وعبرها التربوية", description = "رحلة إيمانية مع قصص أصحاب الكهف ويوسف وموسى ومريم عليهم السلام واستخراج الدروس العملية.", subject = "علوم القرآن", gradeLevel = "جميع المستويات", teacherName = "الشيخ محمد صديق المنشاوي", lessonsCount = 12, durationHours = 6, priceText = "مجاني", imageKey = "tech"),
        Course(id = "bi_course_baqarah", title = "الوقوف مع سورة البقرة", description = "خريطة شاملة لمقاصد سورة البقرة وأبرز آياتها في الإيمان والصبر والدعاء والحياة الأسرية.", subject = "تفسير", gradeLevel = "متوسط", teacherName = "الشيخ ماهر المعيقلي", lessonsCount = 16, durationHours = 8, priceText = "مجاني", imageKey = "hero"),
        Course(id = "bi_course_kahf", title = "تدبر سورة الكهف يوم الجمعة", description = "وقفة مع القصص الأربع في سورة الكهف: الفتية، وصاحب الجنتين، وموسى والخضر، وذي القرنين.", subject = "تفسير", gradeLevel = "جميع المستويات", teacherName = "الشيخ سعود الشريم", lessonsCount = 8, durationHours = 4, priceText = "مجاني", imageKey = "hall"),
        Course(id = "bi_course_waqf", title = "أحكام الوقف والابتداء", description = "كيف تقف وتبتدئ في التلاوة بما يحفظ المعنى ويُجمّل الأداء والخشوع.", subject = "تجويد", gradeLevel = "متقدم", teacherName = "الشيخ عبد الرحمن السديس", lessonsCount = 9, durationHours = 4, priceText = "مجاني", imageKey = "science"),
        Course(id = "bi_course_adhkar", title = "فقه الأذكار والدعاء المأثور", description = "تعلم أذكار الصباح والمساء وبعد الصلاة وفهم معانيها وأثرها في طمأنينة القلب.", subject = "أذكار", gradeLevel = "جميع المستويات", teacherName = "الشيخ هاني الرفاعي", lessonsCount = 10, durationHours = 4, priceText = "مجاني", imageKey = "math"),
        Course(id = "bi_course_mudood", title = "إتقان المدود والتنغيم الهادئ", description = "تطبيق عملي للمد المتصل والمنفصل واللازم والعارض للسكون في قراءة السور الطوال.", subject = "قراءات", gradeLevel = "متوسط", teacherName = "الشيخ أبو بكر الشاطري", lessonsCount = 11, durationHours = 5, priceText = "مجاني", imageKey = "tech")
    )

    private fun realVid(
        id: String,
        title: String,
        description: String,
        url: String,
        courseId: String,
        courseTitle: String,
        teacherName: String,
        duration: String,
        imageKey: String,
        thumbnailUrl: String = "",
        mediaKind: String = "video"
    ) = VideoLesson(
        id = id,
        title = title,
        description = description,
        videoUrl = url,
        courseId = courseId,
        courseTitle = courseTitle,
        teacherName = teacherName,
        durationText = duration,
        imageKey = imageKey,
        thumbnailUrl = thumbnailUrl,
        mediaKind = mediaKind
    )

    /**
     * 24/7 REAL Live TV HLS streams from the Two Holy Mosques (verified HTTP 200 application/vnd.apple.mpegurl).
     */
    val liveChannels: List<VideoLesson> = listOf(
        realVid(
            id = "live_tv_quran_makkah",
            title = "بث مباشر: قناة القرآن الكريم — مكة المكرمة",
            description = "بث تلفزيوني حي 24/7 من رحاب المسجد الحرام بمكة المكرمة مع تلاوات وصلوات الحرم المكي.",
            url = "https://win.holol.com/live/quran/playlist.m3u8",
            courseId = "live_haramain",
            courseTitle = "بث مباشر 24/7",
            teacherName = "المسجد الحرام بمكة",
            duration = "مباشر الآن",
            imageKey = "hall",
            mediaKind = "live"
        ),
        realVid(
            id = "live_tv_sunnah_madinah",
            title = "بث مباشر: قناة السنة النبوية — المدينة المنورة",
            description = "بث تلفزيوني حي 24/7 من رحاب المسجد النبوي الشريف بالمدينة المنورة.",
            url = "https://win.holol.com/live/sunnah/playlist.m3u8",
            courseId = "live_haramain",
            courseTitle = "بث مباشر 24/7",
            teacherName = "المسجد النبوي بالمدينة",
            duration = "مباشر الآن",
            imageKey = "hero",
            mediaKind = "live"
        )
    )

    /**
     * 28 REAL verified HTTPS MP4 Quran & Tadabbur videos + 2 live Haramain TV channels.
     * Every single URL was probed and confirmed HTTP 200 OK (video/mp4 or m3u8).
     */
    val videos: List<VideoLesson> = liveChannels + listOf(
        realVid("v_maher_nafhat", "نفحات إيمانية مرئية — ماهر المعيقلي", "مقطع فيديو قرآني خاشع بصوت الشيخ ماهر المعيقلي بجودة HD.", "https://upload.mp3quran.net/group2_nafhat/maher.mp4", "bi_course_baqarah", "نفحات إيمانية", "ماهر المعيقلي", "فيديو مرئي", "hero", "https://www.mp3quran.net/uploads/videos/md/maher-4.jpeg"),
        realVid("v_maher_pbuh", "الصلاة على النبي ﷺ — ماهر المعيقلي", "تلاوة ورسالة إيمانية مرئية من رحاب الذكر الحكيم.", "https://upload.mp3quran.net/group1_pbuh/maher.mp4", "bi_course_adhkar", "الصلاة على النبي", "ماهر المعيقلي", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/maher-2.jpeg"),
        realVid("v_basit_pbuh", "تلاوة مرئية خاشعة — عبد الباسط عبد الصمد", "مقطع فيديو نقي لصوت مكة الشيخ عبد الباسط عبد الصمد.", "https://upload.mp3quran.net/group1_pbuh/basit.mp4", "bi_course_makharij", "الصلاة على النبي", "عبد الباسط عبد الصمد", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/basit.jpeg"),
        realVid("v_minshawi_pbuh", "المدرسة الخاشعة — محمد صديق المنشاوي", "فيديو مؤثر بصوت الشيخ محمد صديق المنشاوي رحمه الله.", "https://upload.mp3quran.net/group1_pbuh/minsh.mp4", "bi_course_stories", "الصلاة على النبي", "محمد المنشاوي", "فيديو مرئي", "math", "https://www.mp3quran.net/uploads/videos/md/minsh.jpeg"),
        realVid("v_sudais_nafhat", "نفحات من الحرم المكي — عبد الرحمن السديس", "تلاوة مرئية مهيبة بصوت إمام وخطيب المسجد الحرام.", "https://upload.mp3quran.net/group2_nafhat/sds.mp4", "bi_course_waqf", "نفحات إيمانية", "عبد الرحمن السديس", "فيديو مرئي", "hero", "https://www.mp3quran.net/uploads/videos/md/sds-1.jpeg"),
        realVid("v_sudais_pbuh", "الصلاة على النبي ﷺ — عبد الرحمن السديس", "مقطع فيديو قرآني مبارك بصوت الشيخ السديس.", "https://upload.mp3quran.net/group1_pbuh/sds.mp4", "bi_course_adhkar", "الصلاة على النبي", "عبد الرحمن السديس", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/sds.jpeg"),
        realVid("v_shuraym_pbuh", "تلاوة الحرم المكي — سعود الشريم", "مقطع مرئي متقن بصوت الشيخ سعود الشريم.", "https://upload.mp3quran.net/group1_pbuh/shur.mp4", "bi_course_kahf", "الصلاة على النبي", "سعود الشريم", "فيديو مرئي", "hero", "https://www.mp3quran.net/uploads/videos/md/shur.jpeg"),
        realVid("v_hudhaify_pbuh", "المسجد النبوي الشريف — علي الحذيفي", "مقطع فيديو هادئ ورصين بصوت الشيخ علي بن عبد الرحمن الحذيفي.", "https://upload.mp3quran.net/group1_pbuh/hthfi.mp4", "bi_course_waqf", "الصلاة على النبي", "علي الحذيفي", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/hthfi.jpeg"),
        realVid("v_ajamy_pbuh", "تلاوة روحانية مؤثرة — أحمد بن علي العجمي", "فيديو عذب ومؤثر بصوت الشيخ أحمد العجمي.", "https://upload.mp3quran.net/group1_pbuh/ajm.mp4", "bi_course_stories", "الصلاة على النبي", "أحمد العجمي", "فيديو مرئي", "math", "https://www.mp3quran.net/uploads/videos/md/ajm.jpeg"),
        realVid("v_shatri_pbuh", "تلاوة السكينة — أبو بكر الشاطري", "مقطع مرئي هادئ ومريح للنفس بصوت الشيخ أبو بكر الشاطري.", "https://upload.mp3quran.net/group1_pbuh/shatri.mp4", "bi_course_mudood", "الصلاة على النبي", "أبو بكر الشاطري", "فيديو مرئي", "science", "https://www.mp3quran.net/uploads/videos/md/shatri.jpeg"),
        realVid("v_yasser_nafhat", "نفحات خاشعة — ياسر الدوسري", "فيديو قرآني مؤثر بصوت إمام المسجد الحرام الشيخ ياسر الدوسري.", "https://upload.mp3quran.net/group2_nafhat/yasser.mp4", "bi_course_baqarah", "نفحات إيمانية", "ياسر الدوسري", "فيديو مرئي", "hero", "https://www.mp3quran.net/uploads/videos/md/yasser.jpg"),
        realVid("v_yasser_pbuh", "الصلاة على النبي ﷺ — ياسر الدوسري", "مقطع فيديو مبارك بصوت الشيخ ياسر الدوسري.", "https://upload.mp3quran.net/group1_pbuh/yasser.mp4", "bi_course_adhkar", "الصلاة على النبي", "ياسر الدوسري", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/yasser.jpeg"),
        realVid("v_ghamdi_pbuh", "تلاوة صافية — سعد الغامدي", "فيديو مرئي متقن بصوت الشيخ سعد الغامدي.", "https://upload.mp3quran.net/group1_pbuh/s_gmd.mp4", "bi_course_juz_amma", "الصلاة على النبي", "سعد الغامدي", "فيديو مرئي", "science", "https://www.mp3quran.net/uploads/videos/md/s-gmd.jpeg"),
        realVid("v_balilah_ramadan", "نفحات رمضانية — بندر بليلة", "أجواء رمضانية خاشعة بصوت إمام الحرم المكي بندر بليلة.", "https://upload.mp3quran.net/group3_ramadan/balilah.mp4", "bi_course_kahf", "نفحات رمضانية", "بندر بليلة", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/balilah.jpeg"),
        realVid("v_jleel_nafhat", "نفحات إيمانية — خالد الجليل", "مقطع مرئي باكي وخاشع بصوت الشيخ خالد الجليل.", "https://upload.mp3quran.net/group2_nafhat/jleel.mp4", "bi_course_tafsir_short", "نفحات إيمانية", "خالد الجليل", "فيديو مرئي", "hero", "https://www.mp3quran.net/uploads/videos/md/jleel.jpg"),
        realVid("v_kurdi_nafhat", "نفحات إيمانية — رعد محمد الكردي", "فيديو قرآني شجي بصوت القارئ رعد محمد الكردي.", "https://upload.mp3quran.net/group2_nafhat/kurdi.mp4", "bi_course_juz_amma", "نفحات إيمانية", "رعد محمد الكردي", "فيديو مرئي", "tech", "https://www.mp3quran.net/uploads/videos/md/kurdi.jpg"),
        realVid("v_hazza_nafhat", "تلاوة هادئة مرئية — هزاع البلوشي", "فيديو مريح للنفس بصوت القارئ هزاع البلوشي.", "https://upload.mp3quran.net/group2_nafhat/hazza.mp4", "bi_course_juz_amma", "نفحات إيمانية", "هزاع البلوشي", "فيديو مرئي", "science", "https://www.mp3quran.net/uploads/videos/md/hazza.jpeg"),
        realVid("v_mansour_pbuh", "تذكرة إيمانية — منصور السالمي", "مقطع مرئي مؤثر بصوت الشيخ منصور السالمي.", "https://upload.mp3quran.net/group1_pbuh/mansour.mp4", "bi_course_adhkar", "الصلاة على النبي", "منصور السالمي", "فيديو مرئي", "math", "https://www.mp3quran.net/uploads/videos/md/mansour.jpeg"),
        realVid("v_fares_pbuh", "تلاوة عذبة مرئية — فارس عباد", "مقطع فيديو هادئ ومؤثر بصوت الشيخ فارس عباد.", "https://upload.mp3quran.net/group1_pbuh/frs_a.mp4", "bi_course_tafsir_short", "الصلاة على النبي", "فارس عباد", "فيديو مرئي", "tech", "https://www.mp3quran.net/uploads/videos/md/frs-a.jpeg"),
        realVid("v_ayyub_pbuh", "تلاوة المسجد النبوي — محمد أيوب", "فيديو خاشع بصوت الشيخ محمد أيوب رحمه الله.", "https://upload.mp3quran.net/group1_pbuh/ayyub.mp4", "bi_course_waqf", "الصلاة على النبي", "محمد أيوب", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/ayyub.jpeg"),
        // تدبر القرآن الكريم — فيديوهات MP4 حقيقية
        realVid("tad_fatiha_87", "تدبر سورة الفاتحة: اهدنا الصراط المستقيم", "وقفة تدبر مرئية مع أعظم دعاء في سورة الفاتحة — عبد الله العبيد.", "https://upload.mp3quran.net/tadabbor/87%D8%A7%D9%87%D8%AF%D9%86%D8%A7_%D8%A7%D9%84%D8%B5%D8%B1%D8%A7%D8%B7_%D8%A7%D9%84%D9%85%D8%B3%D8%AA%D9%82%D9%8A%D9%85_-_%D8%B9%D8%A8%D8%AF%D8%A7%D9%84%D9%84%D9%87_%D8%A7%D9%84%D8%B9%D8%A8%D9%8A%D8%AF.mp4", "bi_course_tafsir_short", "تدبر القرآن", "عبد الله العبيد", "تأمل قرآني", "hero", "https://server18.mp3quran.net/tadabor/image/87-video.jpg"),
        realVid("tad_baqarah_01", "تدبر سورة البقرة: الذي جعل لكم الأرض فراشاً", "تأملات قرآنية مرئية من أولى صفحات سورة البقرة.", "https://upload.mp3quran.net/tadabbor/01%D8%A7%D9%84%D8%B0%D9%8A_%D8%AC%D8%B9%D9%84_%D9%84%D9%83%D9%85_%D8%A7%D9%84%D8%A3%D8%B1%D8%B6_%D9%81%D8%B1%D8%A7%D8%B4%D8%A7_-_%D8%AC%D9%85%D8%B9%D8%A7%D9%86_%D8%A8%D8%A7_%D8%B9%D8%A7%D9%85%D8%B1.mp4", "bi_course_baqarah", "تدبر القرآن", "جمعان باعامر", "تأمل قرآني", "math", "https://server18.mp3quran.net/tadabor/image/01-video.jpg"),
        realVid("tad_imran_24", "تدبر آل عمران: وليمحص الله الذين آمنوا", "مقطع تدبر مرئي بصوت الشيخ خالد الجليل.", "https://upload.mp3quran.net/tadabbor/24%D9%88%D9%84%D9%8A%D9%85%D8%AD%D8%B5_%D8%A7%D9%84%D9%84%D9%87_%D8%A7%D9%84%D8%B0%D9%8A%D9%86_%D8%A2%D9%85%D9%86%D9%88%D8%A7_%D8%AE%D8%A7%D9%84%D8%AF_%D8%A7%D9%84%D8%AC%D9%84%D9%8A%D9%84.mp4", "bi_course_tafsir_short", "تدبر القرآن", "خالد الجليل", "تأمل قرآني", "science", "https://server18.mp3quran.net/tadabor/image/24-video.jpg"),
        realVid("tad_anam_32", "تدبر الأنعام: إن يشأ يذهبكم ويستخلف من بعدكم", "تأملات خاشعة مرئية بصوت الشيخ إدريس أبكر.", "https://upload.mp3quran.net/tadabbor/32%D8%A5%D9%86_%D9%8A%D8%B4%D8%A3_%D9%8A%D8%B0%D9%87%D8%A8%D9%83%D9%85_%D9%88%D9%8A%D8%B3%D8%AA%D8%AE%D9%84%D9%81_%D9%85%D9%86_%D8%A8%D8%B9%D8%AF%D9%83%D9%85_-_%D8%A5%D8%AF%D8%B1%D9%8A%D8%B3_%D8%A3%D8%A8%D9%83%D8%B1.mp4", "bi_course_stories", "تدبر القرآن", "إدريس أبكر", "تأمل قرآني", "hero", "https://server18.mp3quran.net/tadabor/image/32-video.jpg"),
        realVid("tad_tawbah_95", "تدبر التوبة: وعلى الثلاثة الذين خُلِّفوا", "درس مؤثر في صدق التوبة والفرج بعد الضيق.", "https://upload.mp3quran.net/tadabbor/95%D9%88%D8%B9%D9%84%D9%89_%D8%A7%D9%84%D8%AB%D9%84%D8%A7%D8%AB%D8%A9_%D8%A7%D9%84%D8%B0%D9%8A%D9%86_%D8%AE%D9%84%D9%81%D9%88%D8%A7_-_%D8%A5%D8%A8%D8%B1%D8%A7%D9%87%D9%8A%D9%85_%D9%85%D8%AF%D9%87%D8%B4.mp4", "bi_course_stories", "تدبر القرآن", "إبراهيم مدهش", "تأمل قرآني", "math", "https://server18.mp3quran.net/tadabor/image/95-video.jpg"),
        realVid("tad_yunus_09", "تدبر يونس: إنما بغيكم على أنفسكم", "وقفة مع سنة الله في العدل والظلم في سورة يونس.", "https://upload.mp3quran.net/tadabbor/09%D8%A5%D9%86%D9%85%D8%A7_%D8%A8%D8%BA%D9%8A%D9%83%D9%85_%D8%B9%D9%84%D9%89_%D8%A3%D9%86%D9%81%D8%B3%D9%83%D9%85_-_%D9%85%D8%B5%D8%B7%D9%81%D9%89_%D9%82%D8%AF%D8%B3%D9%8A.mp4", "bi_course_stories", "تدبر القرآن", "مصطفى قدسي", "تأمل قرآني", "science", "https://server18.mp3quran.net/tadabor/image/09-video.jpg"),
        realVid("tad_hud_02", "تدبر هود: وأما الذين سعدوا ففي الجنة", "بشرى إيمانية مرئية بصوت الشيخ عبد الله الخلف.", "https://upload.mp3quran.net/tadabbor/02%D9%88%D8%A3%D9%85%D8%A7_%D8%A7%D9%84%D8%B0%D9%8A%D9%86_%D8%B3%D8%B9%D8%AF%D9%88%D8%A7_-_%D8%B9%D8%A8%D8%AF%D8%A7%D9%84%D9%84%D9%87_%D8%A7%D9%84%D8%AE%D9%84%D9%81.mp4", "bi_course_stories", "تدبر القرآن", "عبد الله الخلف", "تأمل قرآني", "hall", "https://server18.mp3quran.net/tadabor/image/02-video.jpg"),
        realVid("tad_ibrahim_42", "تدبر إبراهيم: فقال الضعفاء للذين استكبروا", "مشهد مؤثر من آيات سورة إبراهيم — ناصر العصفور.", "https://upload.mp3quran.net/tadabbor/42%D9%81%D9%82%D8%A7%D9%84_%D8%A7%D9%84%D8%B6%D8%B9%D9%81%D8%A7%D8%A1_%D9%84%D9%84%D8%B0%D9%8A%D9%86_%D8%A7%D8%B3%D8%AA%D9%83%D8%A8%D8%B1%D9%88%D8%A7_-_%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D8%B9%D8%B5%D9%81%D9%88%D8%B1.mp4", "bi_course_stories", "تدبر القرآن", "ناصر العصفور", "تأمل قرآني", "tech", "https://server18.mp3quran.net/tadabor/image/42-video.jpg"),
        // 10 فيديوهات MP4 إضافية مؤكدة من MP3Quran
        realVid("v_qht_pbuh", "تلاوة ورسالة مرئية — خالد القحطاني", "مقطع فيديو إيماني خاشع بصوت الشيخ خالد القحطاني.", "https://upload.mp3quran.net/group1_pbuh/qht.mp4", "bi_course_adhkar", "الصلاة على النبي", "خالد القحطاني", "فيديو مرئي", "hero", "https://www.mp3quran.net/uploads/videos/md/qht.jpeg"),
        realVid("v_jhn_pbuh", "الحرم المكي الشريف — عبد الله عواد الجهني", "مقطع فيديو مبارك بصوت إمام المسجد الحرام عبد الله الجهني.", "https://upload.mp3quran.net/group1_pbuh/jhn.mp4", "bi_course_waqf", "الصلاة على النبي", "عبد الله الجهني", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/jhn.jpeg"),
        realVid("v_luhidan_pbuh", "تلاوة مؤثرة — محمد اللحيدان", "مقطع مرئي بصوت القارئ الشيخ محمد اللحيدان.", "https://upload.mp3quran.net/group1_pbuh/luhidan.mp4", "bi_course_stories", "الصلاة على النبي", "محمد اللحيدان", "فيديو مرئي", "math", "https://www.mp3quran.net/uploads/videos/md/luhidan.jpeg"),
        realVid("v_bsfr_pbuh", "تلاوة متقنة — عبد الله بصفر", "مقطع فيديو تعليمي وهادئ بصوت الشيخ عبد الله بصفر.", "https://upload.mp3quran.net/group1_pbuh/bsfr.mp4", "bi_course_tajweed", "الصلاة على النبي", "عبد الله بصفر", "فيديو مرئي", "science", "https://www.mp3quran.net/uploads/videos/md/bsfr.jpeg"),
        realVid("v_ryan_pbuh", "تلاوة عذبة — عادل ريان", "مقطع مرئي هادئ بصوت الشيخ عادل ريان.", "https://upload.mp3quran.net/group1_pbuh/ryan.mp4", "bi_course_juz_amma", "الصلاة على النبي", "عادل ريان", "فيديو مرئي", "tech", "https://www.mp3quran.net/uploads/videos/md/ryan.jpeg"),
        realVid("v_mousa_nafhat", "نفحات إيمانية مرئية — عبد الله الموسى", "فيديو قرآني شجي بصوت القارئ عبد الله الموسى.", "https://upload.mp3quran.net/group2_nafhat/mousa.mp4", "bi_course_tafsir_short", "نفحات إيمانية", "عبد الله الموسى", "فيديو مرئي", "hero", "https://www.mp3quran.net/uploads/videos/md/mousa-1.jpeg"),
        realVid("v_majed_pbuh", "وقفة إيمانية — عبد الرحمن الماجد", "فيديو مؤثر بصوت القارئ عبد الرحمن الماجد.", "https://upload.mp3quran.net/group1_pbuh/a_majed.mp4", "bi_course_adhkar", "الصلاة على النبي", "عبد الرحمن الماجد", "فيديو مرئي", "hall", "https://www.mp3quran.net/uploads/videos/md/a-majed.jpeg"),
        realVid("v_zahrani_pbuh", "تلاوة خاشعة — عبد العزيز الزهراني", "مقطع مرئي متدبر بصوت الشيخ عبد العزيز الزهراني.", "https://upload.mp3quran.net/group1_pbuh/zahrani.mp4", "bi_course_mudood", "الصلاة على النبي", "عبد العزيز الزهراني", "فيديو مرئي", "math", "https://www.mp3quran.net/uploads/videos/md/zahrani.jpeg"),
        realVid("v_osfor_pbuh", "تلاوة مباركة — ناصر العصفور", "فيديو هادئ ومريح للنفس بصوت القارئ ناصر العصفور.", "https://upload.mp3quran.net/group1_pbuh/osfor.mp4", "bi_course_stories", "الصلاة على النبي", "ناصر العصفور", "فيديو مرئي", "science", "https://www.mp3quran.net/uploads/videos/md/osfor.jpeg"),
        realVid("v_habdan_pbuh", "نفحة قرآنية مرئية — صالح الهبدان", "مقطع فيديو إيماني بصوت القارئ صالح الهبدان.", "https://upload.mp3quran.net/group1_pbuh/habdan.mp4", "bi_course_adhkar", "الصلاة على النبي", "صالح الهبدان", "فيديو مرئي", "tech", "https://www.mp3quran.net/uploads/videos/md/habdan.jpeg")
    )

    private fun rec(
        id: String,
        title: String,
        description: String,
        url: String,
        courseId: String,
        courseTitle: String,
        teacherName: String,
        duration: String,
        imageKey: String
    ) = VideoLesson(
        id = id,
        title = title,
        description = description,
        videoUrl = url,
        courseId = courseId,
        courseTitle = courseTitle,
        teacherName = teacherName,
        durationText = duration,
        imageKey = imageKey,
        mediaKind = "audio"
    )

    /**
     * 45 verified direct HTTPS MP3 recitations from cdn.islamic.network across ALL 11 famous reciters.
     */
    val audioRecitations: List<VideoLesson> = listOf(
        rec("bi_vid_fatiha_afasy", "سورة الفاتحة — العفاسي", "تلاوة خاشعة كاملة لسورة الفاتحة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/1.mp3", "bi_course_tafsir_short", "تفسير قصار السور", "مشاري العفاسي", "01:02", "hero"),
        rec("bi_vid_fatiha_minshawi", "سورة الفاتحة — المنشاوي", "تلاوة مؤثرة خاشعة لأم الكتاب.", "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi/1.mp3", "bi_course_tafsir_short", "تفسير قصار السور", "محمد المنشاوي", "00:55", "math"),
        rec("bi_vid_fatiha_sudais", "سورة الفاتحة — السديس", "تلاوة من الحرم المكي الشريف.", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdurrahmaansudais/1.mp3", "bi_course_tafsir_short", "تفسير قصار السور", "عبد الرحمن السديس", "00:46", "hall"),
        rec("bi_vid_baqarah_abdulbasit", "سورة البقرة كاملة — عبد الباسط", "حرز البيت وبركته بتلاوة مرتلة كاملة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdulbasitmurattal/2.mp3", "bi_course_baqarah", "الوقوف مع سورة البقرة", "عبد الباسط عبد الصمد", "02:05:00", "hall"),
        rec("bi_vid_baqarah_afasy", "سورة البقرة كاملة — العفاسي", "تلاوة صافية ومريحة لسورة البقرة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/2.mp3", "bi_course_baqarah", "الوقوف مع سورة البقرة", "مشاري العفاسي", "02:08:00", "hero"),
        rec("bi_vid_baqarah_muaiqly", "سورة البقرة كاملة — ماهر المعيقلي", "تلاوة هادئة من الحرم المكي.", "https://cdn.islamic.network/quran/audio-surah/128/ar.mahermuaiqly/2.mp3", "bi_course_baqarah", "الوقوف مع سورة البقرة", "ماهر المعيقلي", "01:58:00", "tech"),
        rec("bi_vid_imran_husary", "سورة آل عمران — الحصري", "تلاوة تعليمية متقنة بأحكام التجويد.", "https://cdn.islamic.network/quran/audio-surah/128/ar.husary/3.mp3", "bi_course_tajweed", "أساسيات التجويد", "محمود خليل الحصري", "01:18:00", "science"),
        rec("bi_vid_nisa_hudhaify", "سورة النساء — الحذيفي", "تلاوة رصينة من المسجد النبوي الشريف.", "https://cdn.islamic.network/quran/audio-surah/128/ar.hudhaify/4.mp3", "bi_course_waqf", "الوقف والابتداء", "علي الحذيفي", "01:14:00", "hall"),
        rec("bi_vid_anam_shuraym", "سورة الأنعام — سعود الشريم", "تلاوة قوية متقنة لسورة الأنعام.", "https://cdn.islamic.network/quran/audio-surah/128/ar.saoodshuraym/6.mp3", "bi_course_waqf", "الوقف والابتداء", "سعود الشريم", "54:20", "hero"),
        rec("bi_vid_tawbah_shaatree", "سورة التوبة — أبو بكر الشاطري", "تلاوة هادئة ومتدبرة لسورة التوبة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.shaatree/9.mp3", "bi_course_mudood", "إتقان المدود", "أبو بكر الشاطري", "49:30", "science"),
        rec("bi_vid_yunus_ajamy", "سورة يونس — أحمد العجمي", "تلاوة روحانية مؤثرة لسورة يونس.", "https://cdn.islamic.network/quran/audio-surah/128/ar.ahmedajamy/10.mp3", "bi_course_stories", "قصص القرآن", "أحمد العجمي", "36:40", "math"),
        rec("bi_vid_yusuf_minshawi", "سورة يوسف — المنشاوي", "أحسن القصص بتلاوة باكية خاشعة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi/12.mp3", "bi_course_stories", "قصص القرآن", "محمد المنشاوي", "36:14", "math"),
        rec("bi_vid_yusuf_afasy", "سورة يوسف — العفاسي", "تلاوة شجية عذبة لقصة يوسف الصديق.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/12.mp3", "bi_course_stories", "قصص القرآن", "مشاري العفاسي", "38:05", "hero"),
        rec("bi_vid_ibrahim_rifai", "سورة إبراهيم — هاني الرفاعي", "تلاوة مطمئنة تلامس القلب.", "https://cdn.islamic.network/quran/audio-surah/128/ar.hanirifai/14.mp3", "bi_course_stories", "قصص القرآن", "هاني الرفاعي", "18:22", "tech"),
        rec("bi_vid_isra_muaiqly", "سورة الإسراء — ماهر المعيقلي", "تلاوة هادئة لآيات الإسراء وبر الوالدين.", "https://cdn.islamic.network/quran/audio-surah/128/ar.mahermuaiqly/17.mp3", "bi_course_stories", "قصص القرآن", "ماهر المعيقلي", "29:10", "hall"),
        rec("bi_vid_kahf_muaiqly", "سورة الكهف — ماهر المعيقلي", "نور ما بين الجمعتين بصوت هادئ مريح.", "https://cdn.islamic.network/quran/audio-surah/128/ar.mahermuaiqly/18.mp3", "bi_course_kahf", "تدبر سورة الكهف", "ماهر المعيقلي", "27:42", "hall"),
        rec("bi_vid_kahf_afasy", "سورة الكهف — العفاسي", "تلاوة يوم الجمعة بصوت مشاري العفاسي.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/18.mp3", "bi_course_kahf", "تدبر سورة الكهف", "مشاري العفاسي", "28:50", "hero"),
        rec("bi_vid_kahf_abdulbasit", "سورة الكهف — عبد الباسط", "تلاوة مرتلة خاشعة لسورة الكهف.", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdulbasitmurattal/18.mp3", "bi_course_kahf", "تدبر سورة الكهف", "عبد الباسط عبد الصمد", "31:15", "science"),
        rec("bi_vid_maryam_sudais", "سورة مريم — عبد الرحمن السديس", "تلاوة مهيبة مؤثرة من رحاب الحرم المكي.", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdurrahmaansudais/19.mp3", "bi_course_stories", "قصص القرآن", "عبد الرحمن السديس", "16:40", "hero"),
        rec("bi_vid_maryam_ajamy", "سورة مريم — أحمد العجمي", "تلاوة عذبة مؤثرة لسورة مريم.", "https://cdn.islamic.network/quran/audio-surah/128/ar.ahmedajamy/19.mp3", "bi_course_stories", "قصص القرآن", "أحمد العجمي", "17:10", "math"),
        rec("bi_vid_taha_shaatree", "سورة طه — أبو بكر الشاطري", "تلاوة مريحة في قصة موسى عليه السلام.", "https://cdn.islamic.network/quran/audio-surah/128/ar.shaatree/20.mp3", "bi_course_stories", "قصص القرآن", "أبو بكر الشاطري", "25:05", "science"),
        rec("bi_vid_anbiya_husary", "سورة الأنبياء — الحصري", "إتقان وتجويد رائع لدعوات الأنبياء.", "https://cdn.islamic.network/quran/audio-surah/128/ar.husary/21.mp3", "bi_course_tajweed", "أساسيات التجويد", "محمود خليل الحصري", "26:12", "tech"),
        rec("bi_vid_muminoon_minshawi", "سورة المؤمنون — المنشاوي", "خشوع عميق في صفات المؤمنين.", "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi/23.mp3", "bi_course_stories", "قصص القرآن", "محمد المنشاوي", "21:45", "math"),
        rec("bi_vid_nur_sudais", "سورة النور — السديس", "تلاوة مهيبة لآيات النور والعفة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdurrahmaansudais/24.mp3", "bi_course_waqf", "الوقف والابتداء", "عبد الرحمن السديس", "22:30", "hall"),
        rec("bi_vid_furqan_rifai", "سورة الفرقان — هاني الرفاعي", "تلاوة مؤثرة في صفات عباد الرحمن.", "https://cdn.islamic.network/quran/audio-surah/128/ar.hanirifai/25.mp3", "bi_course_adhkar", "الأذكار والدعاء", "هاني الرفاعي", "17:20", "hero"),
        rec("bi_vid_luqman_afasy", "سورة لقمان — العفاسي", "وصايا لقمان لابنه بصوت عذب.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/31.mp3", "bi_course_stories", "قصص القرآن", "مشاري العفاسي", "09:40", "tech"),
        rec("bi_vid_sajdah_shuraym", "سورة السجدة — سعود الشريم", "سورة صلاة فجر الجمعة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.saoodshuraym/32.mp3", "bi_course_waqf", "الوقف والابتداء", "سعود الشريم", "06:35", "hall"),
        rec("bi_vid_yaseen_shuraym", "سورة يس — سعود الشريم", "قلب القرآن بتلاوة متقنة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.saoodshuraym/36.mp3", "bi_course_tafsir_short", "تفسير قصار السور", "سعود الشريم", "14:25", "tech"),
        rec("bi_vid_yaseen_afasy", "سورة يس — العفاسي", "تلاوة خاشعة مؤثرة لسورة يس.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/36.mp3", "bi_course_tafsir_short", "تفسير قصار السور", "مشاري العفاسي", "15:10", "hero"),
        rec("bi_vid_zumar_hudhaify", "سورة الزمر — الحذيفي", "تلاوة متدبرة في رحمة الله والتوبة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.hudhaify/39.mp3", "bi_course_mudood", "إتقان المدود", "علي الحذيفي", "21:40", "science"),
        rec("bi_vid_qaf_minshawi", "سورة ق — المنشاوي", "تلاوة تهز القلوب وتذكر بالآخرة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi/50.mp3", "bi_course_mudood", "إتقان المدود", "محمد المنشاوي", "08:50", "math"),
        rec("bi_vid_rahman_shaatree", "سورة الرحمن — أبو بكر الشاطري", "تلاوة عذبة مفعمة بالسكينة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.shaatree/55.mp3", "bi_course_tafsir_short", "تفسير قصار السور", "أبو بكر الشاطري", "10:15", "science"),
        rec("bi_vid_rahman_abdulbasit", "سورة الرحمن — عبد الباسط", "عروس القرآن بصوت عبد الباسط.", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdulbasitmurattal/55.mp3", "bi_course_makharij", "مخارج الحروف", "عبد الباسط عبد الصمد", "11:40", "hall"),
        rec("bi_vid_waqiah_ajamy", "سورة الواقعة — أحمد العجمي", "تلاوة روحانية مؤثرة لسورة الواقعة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.ahmedajamy/56.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "أحمد العجمي", "11:02", "math"),
        rec("bi_vid_waqiah_muaiqly", "سورة الواقعة — ماهر المعيقلي", "قراءة هادئة مريحة قبل النوم.", "https://cdn.islamic.network/quran/audio-surah/128/ar.mahermuaiqly/56.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "ماهر المعيقلي", "09:50", "tech"),
        rec("bi_vid_mulk_rifai", "سورة الملك — هاني الرفاعي", "المانعة المنجية قبل النوم بصوت هادئ.", "https://cdn.islamic.network/quran/audio-surah/128/ar.hanirifai/67.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "هاني الرفاعي", "07:48", "tech"),
        rec("bi_vid_mulk_afasy", "سورة الملك — العفاسي", "وردك الليلي قبل النوم بصوت العفاسي.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/67.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "مشاري العفاسي", "07:20", "hero"),
        rec("bi_vid_muzzammil_sudais", "سورة المزمل — السديس", "آيات قيام الليل وترتيل القرآن.", "https://cdn.islamic.network/quran/audio-surah/128/ar.abdurrahmaansudais/73.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "عبد الرحمن السديس", "04:12", "hall"),
        rec("bi_vid_insan_shaatree", "سورة الإنسان — الشاطري", "تلاوة رقيقة لجزاء الأبرار في الجنة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.shaatree/76.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "أبو بكر الشاطري", "06:15", "science"),
        rec("bi_vid_naba_hudhaify", "سورة النبأ — علي الحذيفي", "مفتتح جزء عمّ بصوت إمام المسجد النبوي.", "https://cdn.islamic.network/quran/audio-surah/128/ar.hudhaify/78.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "علي الحذيفي", "05:12", "hall"),
        rec("bi_vid_ala_alafasy", "سورة الأعلى — العفاسي", "سورة التسبيح والذكر بتلاوة عذبة.", "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/87.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "مشاري العفاسي", "01:48", "hero"),
        rec("bi_vid_duha_minshawi", "سورة الضحى — المنشاوي", "رسالة طمأنينة ورحمة للقلب الحزين.", "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi/93.mp3", "bi_course_tafsir_short", "تفسير قصار السور", "محمد المنشاوي", "01:15", "math"),
        rec("bi_vid_ikhlas_husary", "سورة الإخلاص — الحصري", "ثلث القرآن الكريم بتجويد تعليمي دقيق.", "https://cdn.islamic.network/quran/audio-surah/128/ar.husary/112.mp3", "bi_course_tajweed", "أساسيات التجويد", "محمود خليل الحصري", "00:35", "science"),
        rec("bi_vid_falaq_minshawi", "سورة الفلق — المنشاوي", "المعوذة الأولى للاستعاذة والحفظ اليومي.", "https://cdn.islamic.network/quran/audio-surah/128/ar.minshawi/113.mp3", "bi_course_tajweed", "أساسيات التجويد", "محمد المنشاوي", "00:42", "math"),
        rec("bi_vid_nas_muaiqly", "سورة الناس — ماهر المعيقلي", "خاتمة المصحف الشريف بصوت مطمئن هادئ.", "https://cdn.islamic.network/quran/audio-surah/128/ar.mahermuaiqly/114.mp3", "bi_course_juz_amma", "حفظ جزء عمّ وتبارك", "ماهر المعيقلي", "00:48", "tech")
    )

    val gallery: List<GalleryPhoto> = listOf(
        GalleryPhoto("bi_gal_1", title = "رحاب المصحف الشريف", category = "مصحف", caption = "المصحف العثماني الكامل مع التفسير الميسر والجلالين", imageKey = "hero"),
        GalleryPhoto("bi_gal_2", title = "المساجد وبيوت الله", category = "مساجد", caption = "مواقيت الصلاة والأذان التلقائي أينما كنت", imageKey = "hall"),
        GalleryPhoto("bi_gal_3", title = "حلقات التجويد والمدارسة", category = "حلقات", caption = "11 قارئاً وأكثر من 45 تلاوة جاهزة مع التنزيل بدون إنترنت", imageKey = "science"),
        GalleryPhoto("bi_gal_4", title = "مجالس الذكر والدعاء", category = "مخطوطات", caption = "أذكار الصباح والمساء والتنبيه الصوتي التلقائي", imageKey = "math"),
        GalleryPhoto("bi_gal_5", title = "مكتبة الاستماع الخاشعة", category = "مصحف", caption = "استماع متواصل بجودة عالية ودعم التحكم بالسرعة", imageKey = "tech"),
        GalleryPhoto("bi_gal_6", title = "دروس وعبر يومية", category = "حلقات", caption = "16 قصة وعبرة وكتب تعليمية للقراءة بدون إنترنت", imageKey = "hero")
    )

    val builtInBooks: List<BuiltInBookGuide> = listOf(
        BuiltInBookGuide(
            id = "book_noon_sakinah",
            title = "ملخص أحكام النون الساكنة والتنوين",
            category = "تجويد",
            pagesLabel = "4 أبواب",
            summary = "دليل مبسط وسريع يجمع الإظهار والإدغام والإقلاب والإخفاء مع أمثلة قرآنية واضحة.",
            chapters = listOf(
                "1. الإظهار الحلقي" to "هو النطق بالنون الساكنة أو التنوين نطقاً واضحاً من غير غنة زائدة إذا جاء بعدها أحد حروف الحلق الستة: (ء، هـ، ع، ح، غ، خ). مثال: مِن خَوفٍ، عَليمٌ حَكيمٌ.",
                "2. الإدغام" to "إدخال النون الساكنة في حرف متحرك بعدها بحيث يصيران حرفاً واحداً مشدداً. حروفه مجموعة في (يرملون): بغنة في (ينمو) وبغير غنة في (ل، ر). مثال: مِن يَعمل، مِن رَبِّهم.",
                "3. الإقلاب" to "قلب النون الساكنة أو التنوين ميماً مخفاة مع بقاء الغنة إذا جاء بعدها حرف الباء فقط. مثال: مِن بَعد، سَميعٌ بَصير.",
                "4. الإخفاء الحقيقي" to "النطق بالنون بصفة بين الإظهار والإدغام مع غنة مقدارها حركتان عند باقي الحروف (15 حرفاً). مثال: مِن قَبل، كُنتُم."
            )
        ),
        BuiltInBookGuide(
            id = "book_khatm_30",
            title = "جدول ختم القرآن في 30 يوماً",
            category = "تحفيظ",
            pagesLabel = "خطة شهرية",
            summary = "خطة عملية مريحة لقراءة جزء كامل يومياً بتوزيع يسير بعد الصلوات الخمس.",
            chapters = listOf(
                "قاعدة الختمة اليسيرة" to "الجزء الواحد يعادل نحو 20 صفحة في مصحف المدينة؛ أي 4 صفحات فقط بعد كل صلاة مكتوبة! وبهذا تختم القرآن الكريم كاملاً في 30 يوماً دون إرهاق.",
                "أوراد الأسبوع الأول (الأجزاء 1-7)" to "بعد الفجر: 4 صفحات • بعد الظهر: 4 صفحات • بعد العصر: 4 صفحات • بعد المغرب: 4 صفحات • بعد العشاء: 4 صفحات.",
                "نصيحة للثبات" to "إذا فاتك ورد صلاة فاقضِه مع الصلاة التالية فوراً ولا تؤجله لليوم القادم، واجعل لك علامة محفوظة في المصحف داخل التطبيق."
            )
        ),
        BuiltInBookGuide(
            id = "book_meem_sakinah",
            title = "أحكام الميم الساكنة والقلقلة",
            category = "تجويد",
            pagesLabel = "3 أبواب",
            summary = "مرجع سريع لأحكام الميم الساكنة وحروف القلقلة ومراتبها.",
            chapters = listOf(
                "الإخفاء الشفوي" to "إذا جاء بعد الميم الساكنة حرف الباء تُخفى الميم بغنة حركتين، مثل: تَرميهِم بِحِجارَة.",
                "إدغام المثلين الصغير" to "إذا جاء بعد الميم الساكنة ميم أخرى تُدغم مع غنة حركتين، مثل: لَهُم مَثَلاً.",
                "القلقلة (قطب جد)" to "اضطراب الحرف عند النطق به ساكناً في خمسة حروف: ق، ط، ب، ج، د. وتكون صغرى وسط الكلمة، وكبرى عند الوقف."
            )
        ),
        BuiltInBookGuide(
            id = "book_asma_husna",
            title = "أسماء الله الحسنى ومعانيها",
            category = "عقيدة وتدبر",
            pagesLabel = "مختارات",
            summary = "وقفة إيمانية مع طائفة من أسماء الله الحسنى ليزداد القلب حباً ويقيناً وتعظيماً.",
            chapters = listOf(
                "الرحمن الرحيم" to "الرحمن: ذو الرحمة الواسعة التي تشمل كل الخلائق. الرحيم: المخصّص للمؤمنين برحمة الهداية والمغفرة والجنة.",
                "الحفيظ الوكيل" to "الحفيظ الذي يحفظ عباده وأعمالهم من الضياع. الوكيل الذي يُفوّض إليه الأمر فيكفي عبده ويهديه.",
                "اللطيف الخبير" to "اللطيف الذي يوصل الخير إلى عباده من طرق خفية لا يشعرون بها. الخبير العالم ببواطن الأمور وخفاياها.",
                "الودود الغفور" to "الودود المحب لأوليائه المحبوب في قلوبهم. الغفور كثير المغفرة والستر مهما عظمت الذنوب لمن تاب."
            )
        ),
        BuiltInBookGuide(
            id = "book_adab_quran",
            title = "مختصر آداب قارئ القرآن",
            category = "أخلاق وآداب",
            pagesLabel = "وصايا جامعة",
            summary = "مستخلص من وصايا العلماء والسلف في كيفية تعظيم كتاب الله والانتفاع به.",
            chapters = listOf(
                "قبل التلاوة" to "الإخلاص لله، والطهارة والوضوء، واختيار مكان هادئ بعيد عن المشتتات، والاستعاذة بالله من الشيطان الرجيم.",
                "أثناء التلاوة" to "الخشوع وحضور القلب، والترتيل وعدم العجلة، وترديد آيات الدعاء والاستغفار والتفاعل مع معاني الرحمة والوعيد.",
                "بعد التلاوة" to "العمل بما قرأت، وحفظ اللسان عن اللغو، وتخصيص وقت يومي ثابت للمراجعة كي لا يُهجر القرآن."
            )
        ),
        BuiltInBookGuide(
            id = "book_mudood",
            title = "جدول أنواع المدود ومقاديرها",
            category = "تجويد",
            pagesLabel = "دليل سريع",
            summary = "كل ما تحتاجه لتضبط مقدار المد الطبيعي والفرعي أثناء التلاوة.",
            chapters = listOf(
                "المد الطبيعي (الأصلي)" to "يُمد مقدار حركتين فقط ولا يتوقف على سبب (همز أو سكون)، مثل: قَالَ، قِيلَ، يَقُولُ.",
                "المد المتصل والمنفصل" to "المتصل (واجب): حرف المد والهمز في كلمة واحدة ويُمد 4 أو 5 حركات (السَّماء). المنفصل (جائز): في كلمتين ويُمد 2 أو 4 أو 5 حركات.",
                "المد اللازم" to "أن يأتي بعد حرف المد سكون أصلي لازم ويُمد 6 حركات وجوباً مثل: الضَّالِّينَ، الحَاقَّةُ."
            )
        ),
        BuiltInBookGuide(
            id = "book_makharij",
            title = "دليل مخارج الحروف الخمسة الرئيسية",
            category = "تجويد",
            pagesLabel = "5 مخارج",
            summary = "تصنيف واضح لمخارج الحروف العربية لتسهيل تصحيح النطق في التلاوة.",
            chapters = listOf(
                "الجوف والحلق" to "الجوف يخرج منه حروف المد الثلاثة (ا، و، ي). والحلق يخرج منه ستة أحرف في ثلاث طبقات: أقصاه (ء، هـ)، وسطه (ع، ح)، أدناه (غ، خ).",
                "اللسان" to "أوسع المخارج ويضم 18 حرفاً، مثل القاف والكاف والضاد واللام والنون والراء والسين والصاد.",
                "الشفتان والخيشوم" to "الشفتان للفاء والباء والميم والواو غير المدية، والخيشوم للغنة الملازمة للنون والميم المشددتين والمخفاتين."
            )
        ),
        BuiltInBookGuide(
            id = "book_ruqyah_guide",
            title = "ملخص الرقية الشرعية الصحيحة",
            category = "أذكار",
            pagesLabel = "آيات وأدعية",
            summary = "الآيات والأدعية الثابتة من القرآن والسنة للتحصين والسكينة والشفاء بإذن الله.",
            chapters = listOf(
                "آيات الرقية الجامعة" to "قراءة سورة الفاتحة (7 مرات)، آية الكرسي، آخر آيتين من سورة البقرة، وسورة الإخلاص والفلق والناس (3 مرات) مع النفث اللطيف.",
                "أدعية نبوية ثابتة" to "باسم الله أرقيك من كل شيء يؤذيك... • أذهب الباس رب الناس اشف وأنت الشافي... • أعوذ بكلمات الله التامات من شر ما خلق."
            )
        ),
        BuiltInBookGuide(
            id = "book_salah_khushu",
            title = "مفاتيح الخشوع في الصلاة",
            category = "عبادات",
            pagesLabel = "5 خطوات",
            summary = "برنامج عملي قصير للتدرب على حضور القلب والسكينة في الصلوات الخمس.",
            chapters = listOf(
                "التهيئة قبل الصلاة" to "إسباغ الوضوء، ترديد الأذان، وإفراغ الذهن من الملهيات لحظة الوقوف بين يدي الله.",
                "التدبر والاطمئنان" to "قراءة الفاتحة بتمهل والوقوف على رأس كل آية، واستشعار قربك من الله في السجود مع الدعاء الخالص."
            )
        ),
        BuiltInBookGuide(
            id = "book_asma_dua",
            title = "كيف تدعو الله بأسمائه الحسنى",
            category = "عقيدة وتدبر",
            pagesLabel = "نماذج عملية",
            summary = "ربط حاجات قلبك اليومية بالاسم الإلهي المناسب أثناء الدعاء والمناجاة.",
            chapters = listOf(
                "في الرزق وتيسير الأمر" to "نادِ: يا رزاق يا كريم يا فتاح يا وهاب — مع الأخذ بالأسباب وحسن الظن بالله.",
                "في الشدة والمرض والذنب" to "نادِ: يا شافي يا لطيف يا مجيب يا غفور يا تواب — وأكثر من الصلاة على النبي ﷺ في مفتتح الدعاء وختامه."
            )
        )
    )

    val exams: List<InteractiveExam> = listOf(
        InteractiveExam(
            id = "bi_exam_tajweed_1",
            title = "اختبار أساسيات التجويد",
            subject = "تجويد",
            durationMinutes = 10,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("كم عدد حروف الإظهار الحلقي؟", listOf("4 حروف", "6 حروف", "5 حروف", "7 حروف"), 1, "حروف الإظهار الحلقي ستة: الهمزة والهاء والعين والحاء والغين والخاء."),
                ExamQuestion("ما هي حروف القلقلة المجموعة في (قطب جد)؟", listOf("ق ط ب ج د", "ي ر م ل و ن", "ص ض ط ظ", "ف ث ح خ"), 0, "حروف القلقلة خمسة مجموعة في قولهم: قُطْبُ جَدّ."),
                ExamQuestion("ما حكم النون الساكنة إذا جاء بعدها حرف الباء؟", listOf("إدغام", "إظهار", "إقلاب", "إخفاء"), 2, "حرف الباء هو حرف الإقلاب الوحيد."),
                ExamQuestion("كم حركة يُمد المد الطبيعي (الأصلي)؟", listOf("حركة واحدة", "حركتان", "أربع حركات", "ست حركات"), 1, "المد الطبيعي يُمد مقدار حركتين فقط.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_quran_general",
            title = "معلومات عامة في القرآن الكريم",
            subject = "علوم القرآن",
            durationMinutes = 10,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("كم عدد سور القرآن الكريم؟", listOf("112 سورة", "114 سورة", "116 سورة", "110 سور"), 1, "عدد سور القرآن الكريم 114 سورة."),
                ExamQuestion("ما هي أطول سورة في القرآن الكريم؟", listOf("آل عمران", "النساء", "البقرة", "الأعراف"), 2, "سورة البقرة وعدد آياتها 286 آية."),
                ExamQuestion("ما السورة التي تسمى بقلب القرآن؟", listOf("سورة الكهف", "سورة يس", "سورة الملك", "سورة الرحمن"), 1, "سورة يس تُسمّى قلب القرآن."),
                ExamQuestion("أي سورة لا تبدأ بالبسملة؟", listOf("سورة الأنفال", "سورة التوبة", "سورة النمل", "سورة محمد"), 1, "سورة التوبة هي السورة الوحيدة بلا بسملة في بدايتها.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_stories",
            title = "دروس وقصص الأنبياء",
            subject = "تفسير",
            durationMinutes = 8,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("في أي سورة وردت قصة أصحاب الكهف؟", listOf("مريم", "الكهف", "الأنبياء", "القصص"), 1, "وردت قصة فتية الكهف في سورة الكهف."),
                ExamQuestion("من النبي الذي أُلقي في الجب ثم صار على خزائن الأرض؟", listOf("موسى عليه السلام", "يوسف عليه السلام", "يونس عليه السلام", "سليمان عليه السلام"), 1, "نبي الله يوسف الصديق عليه السلام."),
                ExamQuestion("ما الدعاء الذي نادى به يونس عليه السلام في بطن الحوت؟", listOf("رب اشرح لي صدري", "لا إله إلا أنت سبحانك إني كنت من الظالمين", "ربنا آتنا في الدنيا حسنة", "رب زدني علماً"), 1, "قال تعالى: فَنَادَىٰ فِي الظُّلُمَاتِ أَن لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_baqarah_kahf",
            title = "اختبار سورتي البقرة والكهف",
            subject = "تفسير",
            durationMinutes = 10,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("ما أعظم آية في كتاب الله وتوجد في سورة البقرة؟", listOf("آية الدين", "آية الكرسي", "خواتيم البقرة", "آية الصيام"), 1, "آية الكرسي (البقرة: 255) هي أعظم آية في القرآن."),
                ExamQuestion("كم قصة رئيسية وردت في سورة الكهف؟", listOf("قصتان", "ثلاث قصص", "أربع قصص", "خمس قصص"), 2, "أصحاب الكهف، صاحب الجنتين، موسى والخضر، وذو القرنين."),
                ExamQuestion("ما السورة التي يُستحب قراءتها كل يوم جمعة؟", listOf("الواقعة", "الكهف", "الملك", "القلم"), 1, "سورة الكهف نور ما بين الجمعتين.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_mudood",
            title = "المدود والمخارج للمتقدمين",
            subject = "تجويد",
            durationMinutes = 8,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("ما مقدار المد اللازم في كلمة (الضالّين)؟", listOf("حركتان", "أربع حركات", "ست حركات", "ثلاث حركات"), 2, "المد اللازم الكلمي المثقل يُمد 6 حركات وجوباً."),
                ExamQuestion("ما حكم الميم الساكنة إذا جاء بعدها حرف الباء؟", listOf("إخفاء شفوي", "إظهار شفوي", "إقلاب", "قلقلة"), 0, "تُخفى الميم الساكنة بغنة عند الباء ويُسمى إخفاءً شفوياً."),
                ExamQuestion("حروف الإدغام بغير غنة هي:", listOf("ي ن م و", "ل ر", "ق ط ب ج د", "ء هـ"), 1, "الإدغام بغير غنة في اللام والراء فقط.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_adhkar",
            title = "الأذكار والأدعية المأثورة",
            subject = "أذكار",
            durationMinutes = 8,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("ما الذكر الذي يُسمّى سيد الاستغفار؟", listOf("أستغفر الله", "اللهم أنت ربي لا إله إلا أنت...", "سبحان الله وبحمده", "لا حول ولا قوة إلا بالله"), 1, "حديث شداد بن أوس في الصحيح: اللهم أنت ربي لا إله إلا أنت خلقتني وأنا عبدك..."),
                ExamQuestion("أي السور تُقرأ 3 مرات صباحاً ومساءً فتكفي من كل شيء؟", listOf("الإخلاص والمعوذتان", "يس والملك", "الضحى والشرح", "الفيل وقريش"), 0, "قل هو الله أحد والمعوذتان ثلاث مرات حين تصبح وحين تمسي."),
                ExamQuestion("كم عدد التسبيحات بعد الصلاة المكتوبة؟", listOf("10 لكل ذكر", "33 لكل من سبحان الله والحمد لله والله أكبر", "50 مرة", "7 مرات"), 1, "33 تسبيحة، 33 تحميدة، 33 تكبيرة وتُختم بالتهليل.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_makharij",
            title = "مخارج الحروف والتفخيم",
            subject = "تجويد",
            durationMinutes = 8,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("من أين تخرج حروف المد الثلاثة (ا، و، ي)؟", listOf("الحلق", "الجوف", "الخيشوم", "الشفتان"), 1, "الجوف هو الخلاء داخل الفم والحلق وتخرج منه حروف المد الثلاثة."),
                ExamQuestion("ما هي حروف التفخيم المجموعة في عبارة:", listOf("خص ضغط قظ", "يرملون", "قطب جد", "فحثه شخص سكت"), 0, "حروف الاستعلاء (التفخيم الدائم) سبعة مجموعة في: خُصَّ ضَغْطٍ قِظْ."),
                ExamQuestion("من أين تخرج الغنة المصاحبة للنون والميم؟", listOf("طرف اللسان", "الخيشوم", "أدنى الحلق", "أقصى اللسان"), 1, "الغنة صوت لذيذ يخرج من الخيشوم.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_seerah",
            title = "نفحات من السيرة والهجرة",
            subject = "السيرة وعبر",
            durationMinutes = 8,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("من كان رفيق النبي ﷺ في غار ثور أثناء الهجرة؟", listOf("عمر بن الخطاب", "أبو بكر الصديق", "علي بن أبي طالب", "عثمان بن عفان"), 1, "قال تعالى: إِذْ هُمَا فِي الْغَارِ إِذْ يَقُولُ لِصَاحِبِهِ لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا."),
                ExamQuestion("ما أول مسجد بُني في الإسلام عند الهجرة؟", listOf("المسجد النبوي", "مسجد قباء", "المسجد الأقصى", "مسجد القبلتين"), 1, "مسجد قباء أسسه النبي ﷺ عند قدومه المدينة."),
                ExamQuestion("في أي ليلة أُنزل القرآن الكريم؟", listOf("ليلة الإسراء", "ليلة القدر", "ليلة عرفة", "أول محرم"), 1, "قال تعالى: إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ.")
            )
        ),
        InteractiveExam(
            id = "bi_exam_juz_amma",
            title = "مراجعة قصار السور وجزء عمّ",
            subject = "تحفيظ",
            durationMinutes = 8,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("أي سورة تُعدّل ثلث القرآن الكريم؟", listOf("سورة الكافرون", "سورة الإخلاص", "سورة الفاتحة", "سورة العصر"), 1, "سورة الإخلاص تعدل ثلث القرآن كما صح عن النبي ﷺ."),
                ExamQuestion("ما هي أقصر سورة في القرآن الكريم؟", listOf("سورة الإخلاص", "سورة الكوثر", "سورة العصر", "سورة النصر"), 1, "سورة الكوثر ثلاث آيات قصيرة."),
                ExamQuestion("بأي سورة يبدأ الجزء الثلاثون (جزء عمّ)؟", listOf("سورة النازعات", "سورة النبأ", "سورة عبس", "سورة التكوير"), 1, "يبدأ جزء عمّ بسورة النبأ (عمّ يتساءلون).")
            )
        ),
        InteractiveExam(
            id = "bi_exam_prayer_adhan",
            title = "فقه الأذان ومواقيت الصلاة",
            subject = "عبادات",
            durationMinutes = 8,
            passingScore = 60,
            questions = listOf(
                ExamQuestion("ماذا يقول السامع عند قول المؤذن: حيّ على الصلاة؟", listOf("صدق وبر", "لا حول ولا قوة إلا بالله", "سبحان الله", "الحمد لله"), 1, "السنة إجابة المؤذن بقول: لا حول ولا قوة إلا بالله."),
                ExamQuestion("ما هي العبارة التي تُزاد في أذان الفجر؟", listOf("الصلاة جامعة", "الصلاة خير من النوم", "حيّ على الفجر", "الله أعظم"), 1, "يقول المؤذن مرتين بعد حيّ على الفلاح: الصلاة خير من النوم."),
                ExamQuestion("أي دعاء يُقال بعد الفراغ من سماع الأذان؟", listOf("دعاء الاستفتاح", "اللهم رب هذه الدعوة التامة...", "دعاء الركوب", "كفارة المجلس"), 1, "من قال: اللهم رب هذه الدعوة التامة والصلاة القائمة... حلت له شفاعة النبي ﷺ.")
            )
        )
    )

    val lessonsAndReflections: List<IslamicLesson> = listOf(
        IslamicLesson("lesson_kahf", "قصة أصحاب الكهف وثبات الإيمان", "قصص القرآن", 4, "كيف حفظ الله فتيةً آمنوا بربهم وسط فتن الزمان وأخرجهم بعد ثلاثمئة سنة آيةً للناس.", "كان أصحاب الكهف فتيةً شباباً اختاروا الحفاظ على دينهم وصدق توكلهم، وتركوا متاع الدنيا فراراً بإيمانهم إلى كهفٍ في الجبل.\n\nلما لجؤوا إلى الله صادقين، لم يُضيّعهم سبحانه؛ بل هيّأ لهم من أمرهم رشداً، فألقى عليهم النوم سنين طويلة وحماهم برعايته.\n\nوحين أيقظهم الله، صاروا آيةً خالدةً أن البعث حق وأن الله ناصرٌ لمن صدق معه.", "من ترك شيئاً لله صادقاً، حفظه الله وهيّأ له من لطفه ما لا يخطر على بال.", "إِنَّهُمْ فِتْيَةٌ آمَنُوا بِرَبِّهِمْ وَزِدْنَاهُمْ هُدًى (الكهف: 13)"),
        IslamicLesson("lesson_yusuf", "صبر يوسف عليه السلام وعاقبة الإحسان", "دروس وعبر", 5, "رحلة من ظلمة البئر والسجن إلى التمكين والعفو الجميل في أحسن القصص.", "تُعلّمنا سورة يوسف أن الابتلاء قد يكون طريقاً للرفعة والتمكين. فقد تعرض لحسد إخوته، ثم بيع، ثم أُدخل السجن مظلوماً.\n\nوفي كل محطة ظل يوسف محافظاً على إحسانه وأمانته. وحين مكنه الله قابل الإساءة بقوله: لا تثريب عليكم اليوم.\n\nهكذا يحوّل الصبر الجميل المحنَ إلى منحٍ وأبواب فرج.", "الصبر الجميل مع الإحسان والثقة في تدبير الله يحوّل المحن إلى منح.", "إِنَّهُ مَن يَتَّقِ وَيَصْبِرْ فَإِنَّ اللَّهَ لَا يُضِيعُ أَجْرَ الْمُحْسِنِينَ (يوسف: 90)"),
        IslamicLesson("lesson_quran_manners", "آداب حملة القرآن والعيش مع آياته", "تدبر", 3, "وصايا عملية ليكون القرآن قائداً لقلبك ولسانك وسلوكك اليومي.", "القرآن كتاب هداية وحياة؛ أول آدابه إخلاص النية لله، وتخصيص ورد يومي ثابت ولو كان يسيراً، والتمهل والتدبر عند التلاوة.\n\nوأعظم ثمرة للقرآن أن يظهر أثره في خلقك وبرّك وصدقك ولينك مع الناس.", "خير أهل القرآن من جمع بين حسن التلاوة وصدق التدبر وجميل العمل.", "كِتَابٌ أَنزَلْنَاهُ إِلَيْكَ مُبَارَكٌ لِّيَدَّبَّرُوا آيَاتِهِ (ص: 29)"),
        IslamicLesson("lesson_dhikr", "فضل الذكر والاستغفار في تفريج الهموم", "رقائق وأذكار", 3, "لماذا يطمئن القلب بذكر الله وكيف نبني عادة الذكر التلقائي طوال اليوم؟", "القلب يتعب من صخب الحياة، ودواؤه الأعظم دوام ذكر الله تعالى. وللاستغفار بركة عجيبة في انشراح الصدر وزوال الكرب وفتح أبواب التوفيق.\n\nاربط الذكر بأوقات يومك عبر أذكار الصباح والمساء والتذكير التلقائي داخل التطبيق.", "رطّب لسانك بالتسبيح والاستغفار تجد أثره طمأنينةً في قلبك.", "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ (الرعد: 28)"),
        IslamicLesson("lesson_khushu", "أسباب الخشوع في الصلاة", "عبادات", 4, "خطوات عملية بسيطة لتحويل صلاتك إلى لحظة سكينة ولقاء مع الله.", "يبدأ الخشوع قبل التكبير بإسباغ الوضوء والاستعداد عند الأذان. وفي الصلاة اقرأ الفاتحة آيةً آيةً، ونوّع أحياناً في قصار السور.\n\nولا تتعجل في الركوع والسجود؛ فالسجود أقرب موضع يكون فيه العبد من ربه.", "الطمأنينة وفهم ما تقرأ هما مفتاح الخشوع في كل صلاة.", "قَدْ أَفْلَحَ الْمُؤْمِنُونَ ۝ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ (المؤمنون: 1-2)"),
        IslamicLesson("lesson_fatiha", "أسرار سورة الفاتحة: أم الكتاب", "تدبر", 4, "لماذا نقرأ الفاتحة 17 مرة يومياً على الأقل وما الحوار العظيم بينك وبين الله فيها؟", "تبدأ الفاتحة بالثناء على الله والرحمة واليقين بيوم الدين، ثم لحظة العهد: إياك نعبد وإياك نستعين.\n\nوبعدها يطلب العبد أعظم نعمة: الهداية إلى الصراط المستقيم.", "أعظم ما تطلبه من الله كل يوم هو الهداية والثبات على الصراط المستقيم.", "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ (الفاتحة: 6)"),
        IslamicLesson("lesson_hijrah", "دروس من الهجرة النبوية في التخطيط والتوكل", "السيرة وعبر", 4, "كيف جمع النبي ﷺ بين الأخذ الكامل بالأسباب وتمام الثقة في الله.", "أعدّ النبي ﷺ الرفيق الصادق والدليل الخبير والطريق، ثم عند الغار قال مطمئناً: لا تحزن إن الله معنا.\n\nالإيمان الصحيح يجمع بين العمل المتقن والتوكل الصادق.", "الأخذ بالأسباب لا ينافي التوكل، بل هو صدق الإيمان والاعتماد على الله.", "لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا (التوبة: 40)"),
        IslamicLesson("lesson_memorization", "خطة عملية لتثبيت حفظ القرآن الكريم", "تحفيظ", 3, "قاعدة الحصون الخمسة المبسطة للحفظ المتين دون نسيان سريع.", "استمع للسورة الجديدة بصوت الحصري أو العفاسي، واحفظ مقداراً ثابتاً يومياً، وراجع القريب يومياً قبل الجديد، وصلِّ بما حفظت في النوافل.", "القراءة في الصلاة بالمحفوظ الجديد هي أقوى طريقة لتثبيت الآيات.", "وَلَقَدْ يَسَّرْنَا الْقُرْآنَ لِلذِّكْرِ فَهَلْ مِن مُّدَّكِرٍ (القمر: 17)"),
        IslamicLesson("lesson_musa_khidr", "قصة موسى والخضر عليهما السلام", "قصص القرآن", 4, "كيف يخبّئ الله الحكمة والرحمة خلف أحداث قد نظنها شراً في ظاهرها؟", "في سفينةٍ خُرقت وغلامٍ رحل وجدارٍ أُقيم، تعلّم نبي الله موسى أن علم الإنسان محدود وأن تقدير الله فوق إدراكنا.\n\nكم من أمر أحزنك اليوم ثم اكتشفت بعد حين أنه كان نجاةً لك!", "لا تستعجل الحكم على الأقدار، فخلف كل قضاءٍ لله لطفٌ وحكمة.", "وَعَسَىٰ أَن تَكْرَهُوا شَيْئًا وَهُوَ خَيْرٌ لَّكُمْ (البقرة: 216)"),
        IslamicLesson("lesson_yunus", "قصة ذي النون وتفريج الكرب في الظلمات", "قصص القرآن", 3, "حين اشتدت الظلمات الثلاث، فتح التسبيح والاعتراف أبواب النجاة.", "ترك يونس عليه السلام قومه مغاضباً قبل أن يؤذن له، فابتُلي في بطن الحوت وسط ظلمات الليل والبحر والحوت.\n\nفنـادى بقلب صادق: لا إله إلا أنت سبحانك إني كنت من الظالمين، فاستجاب الله له ونجّاه من الغم.", "الاعتراف بالتقصير مع التسبيح الصادق يفتح أبواب الفرج في أشد الأزمات.", "فَاسْتَجَبْنَا لَهُ وَنَجَّيْنَاهُ مِنَ الْغَمِّ (الأنبياء: 88)"),
        IslamicLesson("lesson_parents", "برّ الوالدين في القرآن الكريم", "أخلاق وأذكار", 3, "لماذا قرن الله الإحسان إلى الوالدين بعبادته وحده في أكثر من آية؟", "جعل الله بر الوالدين من أحب الأعمال إليه، وأمرنا حتى بألا نقول لهما أفٍّ، وأن نخفض لهما جناح الذل رحمةً ومحبة.\n\nأجمل برّ يبدأ بابتسامة وكلمة طيبة ودعاء صادق لهما في كل صلاة.", "طريق الجنة ومفتاح البركة في حياتك يمرّ برضا والديك.", "وَقُل رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا (الإسراء: 24)"),
        IslamicLesson("lesson_tawbah", "أمل التوبة والعودة إلى الله مهما كان الذنب", "دروس وعبر", 3, "آية الرحمة الكبرى التي تفتح باب الأمل لكل قلب مثقل بالذنوب.", "من أشد مداخل الشيطان أن يُقنّط العبد من رحمة الله. لكن القرآن ينادينا بلطف: يا عبادي الذين أسرفوا على أنفسهم لا تقنطوا من رحمة الله.\n\nباب التوبة مفتوح لا يُغلق، وكل عودة صادقة يبدّل الله بها السيئات حسنات.", "لا تيأس من رحمة الله مهما تكررت أخطاؤك؛ عُد بقلب صادق يقبلك الغفور.", "إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا (الزمر: 53)"),
        IslamicLesson("lesson_duha", "رسالة سورة الضحى لكل قلب مهموم", "تدبر", 3, "عندما تتأخر الاستجابة أو يشعر الإنسان بالوحدة، تأتي سورة الضحى بلسماً.", "أقسم الله بالضحى وبهدوء الليل ليطمئن نبيه: ما ودّعك ربك وما قلى. تذكّر نعم الله الماضية عليك؛ فمن حفظك وأغناك من قبل لن يتركك الآن.\n\nومقابلة النعم تكون بالرحمة للضعيف وتحديث القلب بفضل الله.", "الصبر في فترات الصمت يسبق أعظم عطاءات الله.", "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ (الضحى: 5)"),
        IslamicLesson("lesson_barakah_time", "سرّ البركة في الوقت واليوم", "دروس وعبر", 3, "كيف يبارك الله في ساعات يومك القليلة فتنجز فيها ما يعجز عنه غيرك؟", "البركة ليست في طول الساعات بل في صدق التوجه فيها. البكور بعد صلاة الفجر، وافتتاح اليوم بالأذكار والقرآن، وتجنّب إهدار الوقت في الجدل واللغو، كلها مفاتيح مضاعفة البركة.", "ابدأ يومك بالفجر والقرآن ترَ كيف يتسع وقتك وينشرح صدرك.", "وَقُرْآنَ الْفَجْرِ ۖ إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا (الإسراء: 78)"),
        IslamicLesson("lesson_ibrahim", "ثقة إبراهيم عليه السلام حين أُلقي في النار", "قصص القرآن", 3, "حَسْبُنَا الله ونِعم الوكيل — الكلمة التي أطفأت ناراً أُججت لهلاك نبي.", "حين اشتد المكر بإبراهيم عليه السلام لم يكن معه جيش ولا نصير ظاهر، إلا يقينه بربه. فلمّا توكل على الله صادقاً، جاء الأمر الإلهي للنار: يا نار كوني برداً وسلاماً على إبراهيم.", "حين يصدق التوكل، يسخّر الله الأسباب التي كنت تراها سبباً للأذى لتكون برداً وسلاماً.", "قُلْنَا يَا نَارُ كُونِي بَرْدًا وَسَلَامًا عَلَىٰ إِبْرَاهِيمَ (الأنبياء: 69)"),
        IslamicLesson("lesson_salawat", "فضل الصلاة على النبي ﷺ يوم الجمعة وكل يوم", "رقائق وأذكار", 2, "عبادة يسيرة اللسان عظيمة الأجر في كفاية الهم ومغفرة الذنب.", "من صلى على النبي ﷺ صلاة واحدة صلى الله عليه بها عشراً. وهي من أعظم أسباب انشراح الصدر، وتيسير الحاجات، وزيادة المحبة للنبي الكريم ﷺ، لا سيما في يوم الجمعة وليلتها.", "أكثر من الصلاة على النبي ﷺ في كل حين تكن من أقرب الناس منه مجلساً.", "يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا (الأحزاب: 56)"),
        IslamicLesson("lesson_maryam", "قصة مريم عليها السلام واليقين بالرزق والفرج", "قصص القرآن", 4, "كيف أنزل الله الرزق والكرامة لمريم في محرابها ووسط أشد لحظات الوحدة.", "أخلصت مريم عليها السلام عبادتها في المحراب فوجدت رزق الله يأتيها من حيث لا تحتسب، وعند ولادتها وحيدةً أمرها الله بسببٍ يسيرٍ: هزّي إليك بجذع النخلة، ليُعلّمنا الجمع بين السبب والتوكل.", "أسبابك الضعيفة مع قدرة الله تصنع المعجزات.", "وَهُزِّي إِلَيْكِ بِجِذْعِ النَّخْلَةِ تُسَاقِطْ عَلَيْكِ رُطَبًا جَنِيًّا (مريم: 25)"),
        IslamicLesson("lesson_luqman", "وصايا لقمان لابنه: منهج التربية الإيمانية", "تدبر", 4, "عشر وصايا ذهبية تصنع شخصية متزنة في العقيدة والعبادة والأخلاق.", "بدأ لقمان بالتوحيد والبعد عن الشرك، ثم بر الوالدين، ثم مراقبة الله، ثم إقامة الصلاة والأمر بالمعروف والصبر، وختم بآداب التعامل مع الناس: ولا تصعر خدك للناس ولا تمش في الأرض مرحاً.", "الأخلاق الجميلة والتواضع جزء أصيل من كمال الإيمان.", "إِنَّ اللَّهَ لَا يُحِبُّ كُلَّ مُخْتَالٍ فَخُورٍ (لقمان: 18)"),
        IslamicLesson("lesson_sulayman", "شكر النعم في قصة سليمان عليه السلام والنملة", "قصص القرآن", 3, "حين أوتي سليمان ملكاً عظيماً، ابتسم من قول نملة وحمد الله متواضعاً.", "لم تُنسِ العظمةُ نبيَّ الله سليمانَ تواضعَه وشكرَه؛ فحين سمع النملة تحذر قومها قال متوجهاً لربه: رب أوزعني أن أشكر نعمتك التي أنعمت علي وعلى والدي.", "الشكر الحقيقي عند النعمة يحفظها ويزيدها ويمنع الكبر.", "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ (النمل: 19)"),
        IslamicLesson("lesson_qalam", "أصحاب الجنة وخطر منع حق الفقير", "دروس وعبر", 3, "درس مؤلم في سورة القلم عن خطورة البخل وتأثير النية السيئة على البركة.", "أقسم أبناء بستان مثمر أن يحصدوا ثمارهم في الخفاء كي لا يدخل عليهم مسكين، فلما استيقظوا وجدوا البستان محترقاً! وحين تابوا واعترفوا عوّضهم الله خيراً منه.", "إخراج الصدقة والزكاة يزيد المال بركةً ويحميه من التلف.", "إِنَّا بَلَوْنَاهُمْ كَمَا بَلَوْنَا أَصْحَابَ الْجَنَّةِ (القلم: 17)"),
        IslamicLesson("lesson_mulk", "سورة الملك: المنجية المانعة قبل النوم", "رقائق وأذكار", 3, "لماذا حرص النبي ﷺ على قراءة سورة الملك كل ليلة قبل أن ينام؟", "تُرسّخ سورة الملك تعظيم الخالق وحسن تدبير الكون، وتذكّر الإنسان أن الحياة والموت ميدان لأحسن العمل لا أكثره فقط. فاجعلها ورداً ثابتاً لك قبل النوم.", "احرص على قراءة سورة الملك كل ليلة تجد بركتها وأمانها.", "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ (الملك: 1)"),
        IslamicLesson("lesson_asr", "سورة العصر: دستور النجاة في ثلاث آيات", "تدبر", 2, "قال الإمام الشافعي: لو ما أنزل الله حجة على خلقه إلا هذه السورة لكفتهم.", "كل إنسان في خسارة بحكم مرور عمره، ولا ينجو إلا من جمع أربع صفات متكاملة: الإيمان الصادق، العمل الصالح، التواصي بالحق، والتواصي بالصبر.", "اجعل وقتك اليومي عامراً بالإيمان والعمل الصالح والنفع للغير.", "وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ (العصر: 3)")
    )
}
