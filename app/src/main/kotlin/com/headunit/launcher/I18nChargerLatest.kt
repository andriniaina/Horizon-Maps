package com.headunit.launcher

/**
 * Hand-written (not made by tr/genlang.py, so a regenerate won't lose them): the "Latest" order in the charger list.
 * Order: the pill's name, what picking it does.
 */
internal object I18nChargerLatest {
    private val keys = listOf(
        "Latest",
        "The chargers that leave 15–25% of the battery when you get to them, the furthest along the route first",
    )

    private val t: Map<String, List<String>> = mapOf(
        "nl" to listOf("Laatst", "De laadpunten waar u met 15–25% accu aankomt, het verst op de route eerst"),
        "de" to listOf("Späteste", "Die Ladestationen, bei denen Sie mit 15–25% Akku ankommen, die weiteste auf der Route zuerst"),
        "fr" to listOf("Le plus tard", "Les bornes où vous arrivez avec 15–25% de batterie, la plus loin sur le trajet d'abord"),
        "es" to listOf("Más tarde", "Los cargadores a los que llega con un 15–25% de batería, el más lejano de la ruta primero"),
        "esar" to listOf("Más tarde", "Los cargadores a los que llegás con un 15–25% de batería, el más lejano de la ruta primero"),
        "esmx" to listOf("Más tarde", "Los cargadores a los que llegas con un 15–25% de batería, el más lejano de la ruta primero"),
        "it" to listOf("Più tardi", "Le colonnine a cui arrivi con il 15–25% di batteria, la più lontana sul percorso per prima"),
        "pt" to listOf("Mais tarde", "Os carregadores onde chega com 15–25% de bateria, o mais longe no percurso primeiro"),
        "ptbr" to listOf("Mais tarde", "Os carregadores onde você chega com 15–25% de bateria, o mais distante no trajeto primeiro"),
        "pl" to listOf("Najpóźniej", "Ładowarki, do których dojedziesz z 15–25% baterii, najdalsza na trasie pierwsza"),
        "th" to listOf("สายที่สุด", "สถานีที่คุณไปถึงโดยเหลือแบตเตอรี่ 15–25% โดยเรียงจากไกลที่สุดบนเส้นทางก่อน"),
        "ja" to listOf("最も遅く", "到着時にバッテリーが 15〜25% 残る充電器を、ルート上で遠い順に表示します"),
        "id" to listOf("Paling akhir", "Pengisi daya yang tersisa 15–25% baterai saat Anda tiba, yang paling jauh di rute lebih dulu"),
        "bg" to listOf("Най-късно", "Станциите, до които пристигате с 15–25% батерия, най-далечната по маршрута първа"),
        "sl" to listOf("Najnovejše", "Polnilnice, do katerih pridete s 15–25% baterije, najbolj oddaljena na poti prva"),
        "ro" to listOf("Cel mai târziu", "Stațiile la care ajungi cu 15–25% baterie, cea mai îndepărtată de pe traseu prima"),
        "eu" to listOf("Beranduena", "Iristean %15–25 bateria geratzen zaizun kargaguneak, ibilbideko urrunena lehenengo"),
        "zh" to listOf("最晚", "抵達時還剩 15–25% 電量的充電站，路線上最遠的排在前面"),
        "zhhk" to listOf("最遲", "抵達時仍剩 15–25% 電量的充電站，路線上最遠的排在前面"),
        "zhs" to listOf("最晚", "到达时还剩 15–25% 电量的充电站，路线上最远的排在前面"),
        "el" to listOf("Πιο αργά", "Οι σταθμοί όπου φτάνεις με 15–25% μπαταρίας, ο πιο μακρινός στη διαδρομή πρώτος"),
        "cs" to listOf("Nejpozději", "Nabíječky, ke kterým dojedeš s 15–25% baterie, nejvzdálenější na trase první"),
        "fi" to listOf("Myöhäisin", "Latauspisteet, joille saavut 15–25% akulla, reitin kaukaisin ensin"),
        "sk" to listOf("Najneskôr", "Nabíjačky, ku ktorým prídeš s 15–25% batérie, najvzdialenejšia na trase prvá"),
        "da" to listOf("Senest", "Ladestationerne, hvor du ankommer med 15–25% batteri, den længst fremme på ruten først"),
        "hr" to listOf("Najkasnije", "Punionice do kojih dolaziš s 15–25% baterije, najudaljenija na ruti prva"),
        "bs" to listOf("Najkasnije", "Punionice do kojih dolaziš sa 15–25% baterije, najudaljenija na ruti prva"),
        "sr" to listOf("Најкасније", "Пуњачи до којих долазиш са 15–25% батерије, најдаљи на рути први"),
        "ms" to listOf("Paling lewat", "Pengecas yang tinggal 15–25% bateri apabila anda tiba, yang paling jauh di laluan dahulu"),
        "hu" to listOf("Legkésőbbi", "A töltők, ahova 15–25% akkuval érkezel, az útvonalon legtávolabbi elöl"),
        "tr" to listOf("En geç", "Vardığınızda %15–25 pil kalan istasyonlar, rotada en uzak olan önce"),
        "ar" to listOf("الأبعد", "الشواحن التي تصل إليها وقد بقي 15–25% من البطارية، الأبعد على المسار أولًا"),
        "he" to listOf("המאוחר ביותר", "העמדות שאליהן מגיעים עם 15–25% סוללה, הרחוקה ביותר במסלול קודם"),
        "ur" to listOf("سب سے بعد", "وہ چارجرز جن تک پہنچنے پر 15–25% بیٹری باقی رہے، راستے پر سب سے آگے والا پہلے"),
        "sv" to listOf("Senast", "Laddarna där du anländer med 15–25% batteri, den längst fram på rutten först"),
        "kn" to listOf("ಅತ್ಯಂತ ತಡವಾಗಿ", "ತಲುಪುವಾಗ 15–25% ಬ್ಯಾಟರಿ ಉಳಿಯುವ ಚಾರ್ಜರ್‌ಗಳು, ಮಾರ್ಗದಲ್ಲಿ ಅತ್ಯಂತ ದೂರದ್ದು ಮೊದಲು"),
        "mr" to listOf("सर्वात उशिरा", "पोहोचल्यावर 15–25% बॅटरी शिल्लक राहणारे चार्जर, मार्गावर सर्वात पुढचे आधी"),
        "nb" to listOf("Senest", "Laderne der du ankommer med 15–25% batteri, den lengst framme på ruten først"),
        "ru" to listOf("Позже", "Станции, куда вы приезжаете с 15–25% батареи, самая дальняя по маршруту первой"),
        "uk" to listOf("Пізніше", "Станції, куди ви приїжджаєте з 15–25% батареї, найдальша на маршруті першою"),
        "vi" to listOf("Muộn nhất", "Các trạm mà bạn đến với 15–25% pin, xa nhất trên lộ trình trước"),
        "ml" to listOf("ഏറ്റവും വൈകി", "എത്തുമ്പോൾ 15–25% ബാറ്ററി ബാക്കിയുള്ള ചാർജറുകൾ, റൂട്ടിൽ ഏറ്റവും ദൂരെയുള്ളത് ആദ്യം"),
        "ta" to listOf("மிகத் தாமதம்", "சேர்ந்ததும் 15–25% பேட்டரி மிச்சமிருக்கும் சார்ஜர்கள், வழியில் மிகத் தொலைவில் உள்ளது முதலில்"),
        "te" to listOf("అత్యంత ఆలస్యం", "చేరుకున్నప్పుడు 15–25% బ్యాటరీ మిగిలే చార్జర్లు, మార్గంలో అత్యంత దూరంలో ఉన్నది ముందు"),
        "ko" to listOf("가장 늦게", "도착할 때 배터리가 15–25% 남는 충전소를 경로상 먼 순서로 보여 줍니다"),
        "ca" to listOf("El més tard", "Els carregadors on arribes amb un 15–25% de bateria, el més llunyà de la ruta primer"),
        "sq" to listOf("Më vonë", "Karikuesit ku mbërrin me 15–25% bateri, më i largëti në rrugë i pari"),
        "mk" to listOf("Најдоцна", "Полначите каде пристигнувате со 15–25% батерија, најдалечниот на маршрутата прв"),
    )

    fun rows(code: String): List<Pair<String, String>> {
        val v = t[code] ?: return emptyList()
        return keys.zip(v)
    }
}
