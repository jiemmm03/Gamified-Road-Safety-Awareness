package com.example.gamifiedroadsafetyawareness.model

/**
 * Complete Bilingual Filipino / Tagalog Localization for all 20 Dagami, Leyte
 * Visual Driving Hazard Simulation Scenarios.
 *
 * Uses the exact official [FIL] Sitwasyon descriptions and accurate translations
 * for all options, explanations, Philippine traffic law citations, and defensive tips.
 */
object SimulationLocalization {

    data class LocalizedScenarioData(
        val titleFil: String,
        val descriptionFil: String,
        val promptFil: String,
        val hazardsFil: List<String>,
        val optionDescriptionsFil: Map<String, String>,
        val optionExplanationsFil: Map<String, String>,
        val hazardIdentifiedFil: String,
        val safetyPrincipleFil: String,
        val recommendedActionFil: String,
        val legalReferenceFil: String = ""
    )

    private val scenarioTranslations: Map<Int, LocalizedScenarioData> = mapOf(
        1 to LocalizedScenarioData(
            titleFil = "01 — Tawiran Malapit sa Dagami Public Market",
            descriptionFil = "Nagmamaneho ka sa pangunahing kalsada papalapit sa Dagami Public Market sa bilis na 30 km/h. Isang matandang tindera na may dalang basket ang tumapak sa pedestrian lane habang may mga nakaparadang tricycle sa gilid.",
            promptFil = "Ano ang pinakaligtas at itinatakda ng batas na dapat gawin?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Matandang tindera na may dalang basket na tumapak sa pedestrian lane",
                "⚠️ Panganib 2: Mga nakaparadang tricycle sa gilid na nakakaharang sa tanaw"
            ),
            optionDescriptionsFil = mapOf(
                "s01_a" to "Bumusina nang tuloy-tuloy at kumabig paikot sa tumatawid upang mapanatili ang bilis.",
                "s01_b" to "Magbawas ng bilis nang maayos, ganap na huminto bago ang linya ng pedestrian lane, at maghintay hanggang makatawid nang buo ang matanda.",
                "s01_c" to "Magbagal nang bahagya sa 15 km/h at dumaan sa likuran ng tumatawid habang naglalakad pa siya.",
                "s01_d" to "Mag-flash ng headlights upang madaliin ang matanda sa pagtawid."
            ),
            optionExplanationsFil = mapOf(
                "s01_a" to "Ang tuloy-tuloy na pagbusina at pag-iwas sa tumatawid sa loob ng pedestrian lane ay labag sa R.A. 4136, Sec. 42(c) at lubhang mapanganib.",
                "s01_b" to "Ayon sa R.A. 4136, Sec. 42(c), dapat magbigay-daan at ganap na huminto ang driver bago ang crosswalk hanggang makatawid nang ligtas ang pedestrian.",
                "s01_c" to "Mapanganib ang paglusot habang naglalakad pa ang matandang may dalang basket dahil maaari siyang matisod o umatras.",
                "s01_d" to "Ang pananakot gamit ang headlights ay maaaring makagulat sa matandang tumatawid at labag sa kanyang karapatan sa tawiran."
            ),
            hazardIdentifiedFil = "Matandang tindera na tumatawid sa pedestrian lane malapit sa Dagami Public Market na may mga nakaparadang tricycle sa gilid.",
            safetyPrincipleFil = "R.A. 4136, Sec. 42(c) — Right-of-Way ng Pedestrians: Dapat magbigay-daan ang mga driver sa mga taong tumatawid sa markadong pedestrian lane.",
            recommendedActionFil = "Sa mataong palengke, natatakpan ng mga nakaparadang tricycle ang paningin. Palaging ihanda ang paa sa preno at asahan ang biglang pagtawid ng tao.",
            legalReferenceFil = "R.A. 4136, Sec. 42(c) — Karapatan sa Daan ng mga Tumatawid sa Markadong Pedestrian Crosswalk."
        ),
        2 to LocalizedScenarioData(
            titleFil = "02 — Dilaw (Amber) na Traffic Light sa Poblacion Intersection",
            descriptionFil = "Papalapit sa isang intersection sa Poblacion sa bilis na 40 km/h, nagpalit ang traffic light mula berde patungong dilaw (amber) nang ikaw ay 35 metro pa mula sa stop line, at walang nakatutok na sasakyan sa iyong likuran.",
            promptFil = "Ano ang pinakaligtas at tamang desisyon ayon sa batas?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Dilaw na ilaw-trapiko na hudyat ng paparating na pulang ilaw",
                "⚠️ Panganib 2: Mga sasakyan sa kabilang kanto ng Poblacion na naghahandang umusad"
            ),
            optionDescriptionsFil = mapOf(
                "s02_a" to "Biglang bilisan sa 65 km/h upang maunahan ang pulang ilaw bago ito magpalit.",
                "s02_b" to "Magpreno nang banayad at kontrolado upang ganap na huminto sa likod ng puting stop line.",
                "s02_c" to "Panatilihin ang 40 km/h at dumiretso sa intersection sa pag-asang aabot pa ang ilaw.",
                "s02_d" to "Biglang idiin ang preno sa huling metro at huminto sa gitna mismo ng pedestrian crosswalk."
            ),
            optionExplanationsFil = mapOf(
                "s02_a" to "Ang pagharurot sa 65 km/h upang habulin ang dilaw na ilaw ay pangunahing sanhi ng T-bone collision sa intersection.",
                "s02_b" to "Sa bilis na 40 km/h at layong 35 metro nang walang nakatutok sa likod, ligtas at obligado ang kontroladong paghinto bago ang stop line.",
                "s02_c" to "Sa 40 km/h, mahigit 3 segundo bago mo marating ang 35 metro—pula na ang ilaw bago ka makatawid.",
                "s02_d" to "Ang huling-metrong biglaang pagpreno ay lumalagpas sa stop line at humaharang sa tawiran ng mga tao."
            ),
            hazardIdentifiedFil = "Pagpalit ng traffic light sa dilaw (amber) sa layong 35 metro sa Poblacion intersection.",
            safetyPrincipleFil = "R.A. 4136 at LTO Traffic Signal Standards — Ang steady yellow light ay babala na malapit nang mag-pula; dapat huminto nang ligtas bago ang crosswalk.",
            recommendedActionFil = "Alamin ang 'point of no return' batay sa iyong bilis. Sa 40 km/h at 35 metrong agwat, obligado ang ligtas na paghinto upang maiwasan ang salpukan.",
            legalReferenceFil = "R.A. 4136 at LTO Traffic Signal Standards — Obligasyon na huminto nang ligtas sa dilaw na ilaw-trapiko bago ang stop line."
        ),
        3 to LocalizedScenarioData(
            titleFil = "03 — Uwian sa School Zone ng Dagami Central School",
            descriptionFil = "Bandang 11:45 AM, nadaanan mo ang asul na babalang 'School Zone / Children Crossing' malapit sa Dagami Central School. Lumalabas ang mga estudyante sa gate at sumasakay sa mga motorsiklo sa gilid ng kalsada.",
            promptFil = "Ano ang pinakaligtas at itinatakda ng batas na hakbang?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mga batang estudyanteng lumalabas sa gate ng Dagami Central School",
                "⚠️ Panganib 2: Mga magulang at motorsiklong nagsasakay ng bata sa magkabilang gilid"
            ),
            optionDescriptionsFil = mapOf(
                "s03_a" to "Ibaba ang bilis sa 20 km/h o mas mababa, patuloy na magmasid sa magkabilang gilid, at maghanda sa biglaang paghinto.",
                "s03_b" to "Panatilihin ang 40 km/h dahil wala namang estudyanteng nakatayo sa gitna ng iyong linya.",
                "s03_c" to "Magbagal sa 30 km/h at gamitin ang kabilang linya upang iwasan ang mga nakaparadang motorsiklo.",
                "s03_d" to "Bumusina nang paulit-ulit sa bilis na 35 km/h upang hindi tumapak sa kalsada ang mga estudyante."
            ),
            optionExplanationsFil = mapOf(
                "s03_a" to "Itinatakda ng R.A. 4136, Sec. 35(b) ang 20 km/h maximum speed limit sa school zones upang makahinto agad kung may batang tumakbo.",
                "s03_b" to "Ang 40 km/h ay doble sa itinakdang 20 km/h limit sa school zone at hindi sapat upang makahinto kung biglang tumawid ang bata.",
                "s03_c" to "Labag pa rin sa 20 km/h limit ang 30 km/h, at mapanganib ang pagsalubong sa kabilang linya sa tapat ng paaralan.",
                "s03_d" to "Ang mabilis na takbo habang bumubusina ay maaaring makataranta sa mga bata at labag sa school zone speed limit."
            ),
            hazardIdentifiedFil = "Oras ng labasan sa Dagami Central School kung saan maraming bata at motorsiklo sa gilid ng daan.",
            safetyPrincipleFil = "R.A. 4136, Sec. 35(b) — Maximum Allowable Speeds: Mahigpit na 20 km/h ang pinakamataas na bilis sa mataong kalsada at school zones.",
            recommendedActionFil = "Madalas biglang tumatakbo ang mga bata sa pagitan ng mga nakaparadang sasakyan. Panatilihing nakahanda ang paa sa preno sa buong school zone.",
            legalReferenceFil = "R.A. 4136, Sec. 35(b) — Mahigpit na 20 km/h Maximum Speed Limit sa mga School Zone."
        ),
        4 to LocalizedScenarioData(
            titleFil = "04 — STOP Sign sa Four-Way Barangay Intersection",
            descriptionFil = "Nakarating ka sa pulang 'STOP' sign sa sangandaan ng barangay kasabay ng isang pampasaherong multicab na paparating mula sa kalsada sa iyong kanan.",
            promptFil = "Paano mo dapat sundin ang STOP sign at batas sa right-of-way?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Sabay na pagdating ng pampasaherong multicab mula sa iyong kanan",
                "⚠️ Panganib 2: Pulang octagonal STOP sign na nag-uutos ng ganap na paghinto"
            ),
            optionDescriptionsFil = mapOf(
                "s04_a" to "Magbagal lamang nang bahagya (rolling stop) at mabilis na umarangkada upang maunahan ang multicab.",
                "s04_b" to "Ganap na huminto, ibigay ang right-of-way sa multicab na nasa iyong kanan, at umusad lamang kapag malinis na ang daan.",
                "s04_c" to "Ganap na huminto, pagkatapos ay maunang tumuloy agad dahil pribadong sasakyan ang minamaneho mo.",
                "s04_d" to "Huminto at kawayan ang multicab na mauna habang dahan-dahang umuusad papasok sa intersection."
            ),
            optionExplanationsFil = mapOf(
                "s04_a" to "Ang hindi ganap na paghinto sa STOP sign at pag-agaw sa daan ng sasakyan sa kanan ay labag sa R.A. 4136, Sec. 42(a) at sanhi ng salpukan.",
                "s04_b" to "Ang ganap na paghinto at pagbibigay-daan sa sasakyang nasa kanan kapag sabay dumating ay eksaktong pagsunod sa STOP sign at R.A. 4136, Sec. 42(a).",
                "s04_c" to "Walang espesyal na prayoridad ang pribadong kotse laban sa multicab; ang sasakyan sa kaliwa ay dapat magparaya sa nasa kanan.",
                "s04_d" to "Bagama't pinagbigyan ang multicab, ang dahan-dahang pag-usad lampas sa stop line ay nakakalito sa kabilang driver; manatiling nakahinto hanggang makalagpas."
            ),
            hazardIdentifiedFil = "Sabay na pagdating sa sangandaan ng barangay na may STOP sign at multicab sa gawing kanan.",
            safetyPrincipleFil = "R.A. 4136, Sec. 42(a) — Right-of-Way Rule: Kapag sabay dumating ang dalawang sasakyan sa intersection, ang driver sa kaliwa ay dapat magbigay-daan sa sasakyan sa kanan.",
            recommendedActionFil = "Palaging ganap na ihinto ang gulong sa octagonal STOP sign, tumingin sa kaliwa-kanan-kaliwa, at makipag-eye contact bago umabante.",
            legalReferenceFil = "R.A. 4136, Sec. 42(a) — Panuntunan sa Right-of-Way sa Sangandaan (Bigyang-daan ang Sasakyan sa Kanan)."
        ),
        5 to LocalizedScenarioData(
            titleFil = "05 — Pagliko Pakanan sa Daraanan ng Bisikleta at Motorsiklo",
            descriptionFil = "Liliko ka pakanan patungo sa isang municipal side street. Sa iyong side mirror, nakita mo ang isang siklista at isang motorsiklo na dumederetso sa pinakakanang bahagi ng kalsada.",
            promptFil = "Ano ang tamang paraan upang maisagawa nang ligtas ang pagliko pakanan?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Siklista at motorsiklong dumederetso sa kanang gilid ng kalsada",
                "⚠️ Panganib 2: Panganib ng 'right-hook' collision kapag humarang sa kanilang daraanan"
            ),
            optionDescriptionsFil = mapOf(
                "s05_a" to "Buksan ang kanang signal light at agad na lumiko pakanan sa harap ng siklista.",
                "s05_b" to "Mag-signal nang 30 metro pa lang, suriin ang salamin at blind spot, pagbigyan munang makalagpas ang siklista at motorsiklo, saka lumiko pakanan.",
                "s05_c" to "Bilisan upang mag-overtake sa motorsiklo, saka biglang kumabig pakanan sa kanilang harap.",
                "s05_d" to "Mag-signal pakanan at biglang huminto sa gitna ng pangunahing linya nang hindi tumatabi."
            ),
            optionExplanationsFil = mapOf(
                "s05_a" to "Ang pagbukas ng signal light ay hindi nagbibigay ng karapatang harangan agad ang dumederetsong siklista.",
                "s05_b" to "Ang pag-signal nang 30 metro nang maaga at pagpapauna sa dumederetsong siklista at rider ay alinsunod sa R.A. 4136, Sec. 44 at 45.",
                "s05_c" to "Ang pag-overtake sa dalawang-gulong na sasakyan para lamang biglang lumiko sa harap nito ay nagdudulot ng matinding 'right-hook' crash.",
                "s05_d" to "Ang biglang paghinto sa gitna ng linya ay maaaring mabangga sa likod at nag-iiwan pa ng siwang sa kanan para sa ibang sumisingit."
            ),
            hazardIdentifiedFil = "Dumederetsong siklista at motorsiklo sa kanang gilid habang ikaw ay nakatakdang lumiko pakanan.",
            safetyPrincipleFil = "R.A. 4136, Sec. 44 at Sec. 45 — Pagbibigay ng Senyas sa Pagliko: Tiyaking ligtas ang pagliko at mag-signal nang hindi bababa sa 30 metro bago lumiko.",
            recommendedActionFil = "Iwasan ang 'right-hook' collision: huwag kailanman mag-overtake sa siklista o rider para lamang biglang lumiko sa harap nila.",
            legalReferenceFil = "R.A. 4136, Sec. 44 & Sec. 45 — Obligasyon sa Pag-signal (30 Metro Bago Lumiko) at Ligtas na Pagmamaniobra."
        ),
        6 to LocalizedScenarioData(
            titleFil = "06 — Agresibong Tumututok (Tailgating) sa Dagami–Tanauan Provincial Road",
            descriptionFil = "Nagmamaneho ka sa legal na 60 km/h limit sa two-lane provincial road. Isang delivery van ang tumutok nang wala pang isang kotse ang layo sa iyong likuran at paulit-ulit na nag-flash ng headlights.",
            promptFil = "Paano mo ligtas na haharapin ang agresibong sasakyan sa iyong likuran?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Delivery van na wala pang isang kotse ang agwat sa likod sa bilis na 60 km/h",
                "⚠️ Panganib 2: Kawalan ng espasyo sa likod kung biglang may huminto sa unahan"
            ),
            optionDescriptionsFil = mapOf(
                "s06_a" to "Tapakan nang bigla ang preno ('brake-check') upang mapilitang dumistansya ang driver ng van.",
                "s06_b" to "Bilisan sa 85 km/h upang makalayo sa tumututok na van.",
                "s06_c" to "Panatilihin ang steady na takbo, dagdagan ang distansya sa sasakyan sa harap, mag-signal pakanan, at bahagyang tumabi nang ligtas kapag maluwag upang makalagpas ang van.",
                "s06_d" to "Magbagal sa 25 km/h sa gitna ng linya upang inisin ang driver sa likod."
            ),
            optionExplanationsFil = mapOf(
                "s06_a" to "Ang pag-brake-check sa sasakyang nakatutok sa 60 km/h ay halos tiyak na magbubunga ng banggaan sa likod at road rage.",
                "s06_b" to "Ang pagpapadala sa pressure upang lumampas sa 60 km/h speed limit ay labag sa R.A. 4136 at nagpapataas ng panganib.",
                "s06_c" to "Ang pagpapalawak ng agwat sa harap at maayos na pagbibigay-daan sa kanan kapag ligtas ay nag-aalis ng panganib alinsunod sa R.A. 4136, Sec. 41(a).",
                "s06_d" to "Ang sadyang pagbagal upang mang-inis ay nagtutulak sa van na mag-overtake nang delikado sa two-lane highway."
            ),
            hazardIdentifiedFil = "Agresibong delivery van na sobrang lapit sa likurang bumper at nagpa-flash ng headlights sa 60 km/h.",
            safetyPrincipleFil = "R.A. 4136, Sec. 41(a) — Pagbibigay-Daan sa Mas Mabilis na Trapiko: Dapat maayos na magbigay-daan sa kanan kapag nilalampasan upang mapanatili ang kaligtasan.",
            recommendedActionFil = "Ang pagdagdag ng espasyo sa harap ay nagbibigay sa iyo ng panahong magpreno nang banayad upang hindi ka mabangga mula sa likod.",
            legalReferenceFil = "R.A. 4136, Sec. 41(a) — Alituntunin sa Pagbibigay-Daan at Defensive Courtesy sa Provincial Highway."
        ),
        7 to LocalizedScenarioData(
            titleFil = "07 — Biglaang Malakas na Buhos ng Ulan sa Madulas na Aspalto",
            descriptionFil = "Pagkatapos ng ilang linggong tag-init, biglang bumuhos ang malakas na ulan sa Dagami. Humalo ang langis sa tubig sa aspalto kaya naging madulas ang kalsada at humina ang visibility.",
            promptFil = "Anong pag-iingat ang dapat mong agad na gawin?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Langis at tubig-ulan sa aspalto na nagbabawas ng 25% sa kapit ng gulong",
                "⚠️ Panganib 2: Malabong tanaw sa kalsada dahil sa malakas na buhos ng ulan"
            ),
            optionDescriptionsFil = mapOf(
                "s07_a" to "Buksan ang hazard blinkers habang tumatakbo sa normal na 60 km/h highway speed.",
                "s07_b" to "Buksan ang low-beam headlights at wipers, bawasan ang bilis nang 20–30%, at doblehin ang following distance sa 4+ na segundo.",
                "s07_c" to "Buksan ang high-beam headlights upang tumagos ang ilaw sa malakas na ulan.",
                "s07_d" to "Magmaneho sa 45 km/h gamit ang parking lights lamang upang makatipid sa baterya."
            ),
            optionExplanationsFil = mapOf(
                "s07_a" to "Delikado ang 60 km/h sa madulas na kalsada, at ang paggamit ng hazard lights habang umaandar ay nakakalito at pumipigil sa turn signals.",
                "s07_b" to "Ang low-beam headlights, pagbawas ng 20–30% sa bilis, at 4+ segundong agwat ay tumutugon sa madulas na kalsada ayon sa R.A. 4136, Sec. 35(a).",
                "s07_c" to "Tumatama pabalik sa iyong mata ang liwanag ng high beam mula sa patak ng ulan at nakakasilaw sa kasalubong.",
                "s07_d" to "Hindi sapat ang parking lights upang makita ang basang kalsada o upang makita ka agad ng ibang motorista sa gitna ng ulan."
            ),
            hazardIdentifiedFil = "Madulas na pinaghalong langis at unang buhos ng ulan sa aspalto kasabay ng mahinang visibility.",
            safetyPrincipleFil = "R.A. 4136, Sec. 35(a) — Paghihigpit sa Bilis: Ang bawat driver ay dapat magmaneho sa maingat at akmang bilis ayon sa panahon at kondisyon ng kalsada.",
            recommendedActionFil = "Ang unang 15 minuto ng ulan matapos ang tag-init ang pinakamadulas dahil sa umangat na langis. Huwag gumamit ng hazard lights habang umaandar.",
            legalReferenceFil = "R.A. 4136, Sec. 35(a) — Maingat at Akmang Bilis Ayon sa Kondisyon ng Panahon at Kalsada."
        ),
        8 to LocalizedScenarioData(
            titleFil = "08 — Biglaang Paghinto ng Jeepney na Walang Signal o Brake Lights",
            descriptionFil = "Isang pampasaherong jeepney 25 metro sa iyong unahan ang biglang kumabig sa gilid at nag-preno nang biglaan upang magsakay ng pasahero nang walang gumaganang brake lights o signal.",
            promptFil = "Ano ang pinakaligtas na kagyat na pagpreno?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Jeepney na biglang huminto 25 metro sa harap nang walang brake lights",
                "⚠️ Panganib 2: Mamasa-masang semento na may 15% bawas sa kapit ng gulong"
            ),
            optionDescriptionsFil = mapOf(
                "s08_a" to "Maglapat ng matatag na progressive threshold braking (o tuloy-tuloy na ABS pressure), tumingin sa salamin, at huminto nang kontrolado sa likod ng jeepney.",
                "s08_b" to "Biglang kumabig sa kabilang linya nang hindi tinitingnan kung may kasalubong.",
                "s08_c" to "apakan nang bigla ang preno hanggang mag-lock ang gulong at hawakan nang matigas ang manibela.",
                "s08_d" to "Bilisan at sumingit sa makipot na kanang gilid ng jeepney."
            ),
            optionExplanationsFil = mapOf(
                "s08_a" to "Ang tuwid na progressive threshold braking (o ABS) ay nagbibigay ng pinakamalakas at kontroladong paghinto sa basang kalsada nang hindi dumudulas.",
                "s08_b" to "Ang biglang pagkabig sa kabilang linya nang walang tingin ay maaaring mauwi sa malagim na head-on collision.",
                "s08_c" to "Kapag nag-lock ang mga gulong sa mamasa-masang kalsada, dudulas nang walang kontrol ang sasakyan at hahaba ang hinto.",
                "s08_d" to "Ang pagsingit sa kanang gilid ng humihintong jeepney ay tiyak na makakabangga sa pasaherong sasakay."
            ),
            hazardIdentifiedFil = "Pampasaherong jeepney na biglang nagpreno nang walang brake lights o signal sa mamasa-masang kalsada.",
            safetyPrincipleFil = "R.A. 4136, Sec. 46 — Pagsasakay at Pagbababa at Ligtas na Distansya: Panatilihin ang sapat na agwat sa harap upang makahinto nang ligtas anumang oras.",
            recommendedActionFil = "Palaging panatilihin ang hindi bababa sa 3-second following rule sa likod ng mga PUV dahil madalas silang biglang huminto para sa pasahero.",
            legalReferenceFil = "R.A. 4136, Sec. 46 — Alituntunin sa Pagsasakay/Pagbababa at Pagpapanatili ng Ligtas na Agwat sa Harap."
        ),
        9 to LocalizedScenarioData(
            titleFil = "09 — Pag-overtake sa Mabagal na Truck ng Palay sa Two-Lane Highway",
            descriptionFil = "Nakasunod ka sa isang truck ng palay na tumatakbo nang 30 km/h sa tuwid na bahagi na may putol-putol na puting linya. Sa unahan, magsisimula ang solid yellow line sa layong 120 metro bago ang bahagyang ahon.",
            promptFil = "Dapat ka bang mag-overtake sa truck ng palay ngayon?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Solid yellow no-passing line na magsisimula 120 metro sa unahan",
                "⚠️ Panganib 2: Bahagyang ahon sa kalsada na nagtatago sa mabilis na kasalubong"
            ),
            optionDescriptionsFil = mapOf(
                "s09_a" to "Magsimulang mag-overtake agad at tapusin ang paglusot sa ibabaw ng solid yellow line sa ahon.",
                "s09_b" to "Manatili sa likod ng truck sa sariling linya at maghintay hanggang makalagpas sa solid yellow zone at malinaw na ang daan.",
                "s09_c" to "Tumutok nang malapit sa truck upang sumilip sa kaliwang gilid habang nakatapak sa gitnang linya.",
                "s09_d" to "Mag-overtake sa kanang lupaing shoulder ng kalsada."
            ),
            optionExplanationsFil = mapOf(
                "s09_a" to "Mahigpit na ipinagbabawal sa R.A. 4136, Sec. 41(b) ang pag-overtake sa solid yellow line at paahon dahil sa panganib ng salpukan.",
                "s09_b" to "Kulang ang 120 metro upang ligtas na malampasan ang mahabang truck bago ang no-passing zone; ang paghihintay ay pumipigil sa head-on crash.",
                "s09_c" to "Ang pagtutok sa likod ng malapad na truck ay humaharang sa iyong tanaw at naglalantad sa iyo sa kasalubong.",
                "s09_d" to "Ilegal at delikado ang paglusot sa hindi sementadong kanang shoulder dahil maaaring mawalan ng kontrol o makasagasa."
            ),
            hazardIdentifiedFil = "Kulang na distansya (120m) sa likod ng mahabang truck ng palay bago ang solid yellow line at paahong bahagi.",
            safetyPrincipleFil = "R.A. 4136, Sec. 41(b) at DPWH Pavement Markings — Bawal mag-overtake sa solid yellow line o papalapit sa tuktok ng ahon na limitado ang tanaw.",
            recommendedActionFil = "Hindi sapat ang 120 metro upang lampasan ang mahabang truck bago ang no-passing zone. Ang pasensya sa kalsada ay pumipigil sa salpukan.",
            legalReferenceFil = "R.A. 4136, Sec. 41(b) & DPWH Pavement Markings — Pagbabawal sa Pag-overtake sa Solid Yellow Line at Paahon."
        ),
        10 to LocalizedScenarioData(
            titleFil = "10 — Biglang Tatawid na Tao Mula sa Harap ng Nakahintong Bus",
            descriptionFil = "Habang nilalampasan ang nakahintong bus na nagkakarga sa gilid ng kalsada, nakita mo ang mga paa sa ilalim ng unahang bumper ng bus—isang pedestrian ang biglang tatawid sa iyong linya.",
            promptFil = "Ano ang dapat mong gawing agarang defensive action?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mga paa ng taong nakita sa ilalim ng bumper ng nakahintong bus",
                "⚠️ Panganib 2: Bulag na pagtawid ng pedestrian na hindi nakikita ang iyong sasakyan"
            ),
            optionDescriptionsFil = mapOf(
                "s10_a" to "Panatilihin ang bilis at bumusina nang malakas sa pag-asang aatras ang pedestrian.",
                "s10_b" to "Magpreno agad, magbigay ng maikling tapik sa busina bilang babala, at maghandang huminto nang buo bago umabot sa harap ng bus.",
                "s10_c" to "Biglang kumabig tatawid sa double yellow line patungo sa kasalubong na trapiko.",
                "s10_d" to "Bilisan ang takbo upang makalagpas sa harap ng bus bago pa makalabas ang tao."
            ),
            optionExplanationsFil = mapOf(
                "s10_a" to "Labag sa R.A. 4136, Sec. 48 ang hindi pagbagal kapag may natukoy nang panganib ng tatawid na pedestrian.",
                "s10_b" to "Ang agarang pagpreno at maikling babalang busina ay nagbibigay-alam sa nakakubling pedestrian at tinitiyak na makakahinto ka nang ligtas.",
                "s10_c" to "Ang biglang pagkabig sa double yellow line ay maglalagay sa iyo sa salpukan sa kasalubong na sasakyan.",
                "s10_d" to "Ang pagbilis sa tapat ng nakakubling panganib ay lalong nagpapalala sa pinsala kung humakbang ang tao."
            ),
            hazardIdentifiedFil = "Pedestrian na biglang lalabas mula sa harap ng nakahintong provincial bus na nagkakarga sa tabi.",
            safetyPrincipleFil = "R.A. 4136, Sec. 48 — Reckless Driving at Tungkulin sa Pag-iingat: Obligado ang driver na mag-ingat upang maiwasang makabangga ng pedestrian sa anumang kalsada.",
            recommendedActionFil = "Ang pagsilip sa ilalim ng mga nakaparadang sasakyan para sa anino o mga paa ay nagbibigay ng mahalagang 1-segundong abiso bago lumabas ang tatawid.",
            legalReferenceFil = "R.A. 4136, Sec. 48 — Tungkulin ng Driver na Mag-ingat Upang Maiwasan ang Pagbangga sa Sinumang Pedestrian."
        ),
        11 to LocalizedScenarioData(
            titleFil = "11 — Nakasisilaw na High-Beam sa Madilim na Kalsada ng Barangay sa Gabi",
            descriptionFil = "Nagmamaneho ka sa gabi sa madilim na kalsada sa pagitan ng mga barangay sa Dagami nang may kasalubong na SUV na naka-high beam at ayaw mag-dim kahit nag-flash ka na.",
            promptFil = "Ano ang pinakaligtas na paraan upang mapanatili ang kontrol sa linya at paningin sa gabi?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Nakasisilaw na high-beam ng kasalubong na SUV na nagdudulot ng panandaliang pagkabulag",
                "⚠️ Panganib 2: Madilim na gilid ng barangay road kung saan maaaring may naglalakad"
            ),
            optionDescriptionsFil = mapOf(
                "s11_a" to "Ilipat din sa high beam ang iyong headlights at iwanang nakabukas bilang ganti.",
                "s11_b" to "Panatilihin sa low beam ang iyong ilaw, magbawas ng bilis, at ibaling ang tingin sa puting linya sa kanang gilid ng kalsada.",
                "s11_c" to "Titigan nang direkta ang nakasisilaw na headlights upang tantiyahin ang puwesto ng SUV.",
                "s11_d" to "Ipikit ang isang mata at panatilihin ang 60 km/h hanggang makalagpas ang sasakyan."
            ),
            optionExplanationsFil = mapOf(
                "s11_a" to "Labag sa R.A. 4136, Sec. 34(c) ang pagganti ng high beam dahil pareho kayong mabubulag ng kasalubong na driver.",
                "s11_b" to "Ang pananatili sa low beam, pagbagal, at pagtingin sa kanang puting edge line ay nagpoprotekta sa iyong night vision at tamang linya.",
                "s11_c" to "Ang pagtitig sa malakas na high beam ay sumisira sa night adaptation ng mata at nagdudulot ng ilang segundong pagkabulag.",
                "s11_d" to "Nawawala ang depth perception kapag nakapikit ang isang mata habang mabilis pa rin ang takbo sa dilim."
            ),
            hazardIdentifiedFil = "Kasalubong na SUV na ayaw magbaba ng nakasisilaw na high-beam headlights sa madilim na kalsada sa Dagami.",
            safetyPrincipleFil = "R.A. 4136, Sec. 34(c) — Paggamit at Pag-dim ng Headlights: Dapat ibaba sa low beam ang ilaw sa loob ng 200 metro ng kasalubong; ang pagganti ay bumubulag sa parehong driver.",
            recommendedActionFil = "Ang pagtingin sa puting linya sa kanang gilid ng kalsada ay nagpapanatili ng iyong paningin sa dilim habang nasa tamang linya ang sasakyan.",
            legalReferenceFil = "R.A. 4136, Sec. 34(c) — Obligasyon sa Pag-dim ng Headlights sa Kasalubong na Sasakyan sa Gabi."
        ),
        12 to LocalizedScenarioData(
            titleFil = "12 — Tumatawid na Kalabaw sa Rural Farm-to-Market Road",
            descriptionFil = "Pagliko sa bahagyang kurbada sa rural road sa Dagami na napapaligiran ng palayan, nakita mo ang isang magsasaka na may akay na dalawang kalabaw sa gilid, at ang isa ay tumapak sa sementadong kalsada.",
            promptFil = "Paano ka dapat magbigay-daan o dumaan nang ligtas sa tapat ng magsasaka at mga kalabaw?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Kalabaw na nakatapak sa sementadong linya ng farm-to-market road",
                "⚠️ Panganib 2: Panganib na magulat at biglang tumakbo sa gitna ang hayop kapag binusinahan"
            ),
            optionDescriptionsFil = mapOf(
                "s12_a" to "Bumusina nang malakas at matagal upang takutin ang mga kalabaw palayo sa kalsada.",
                "s12_b" to "Magbagal nang halos gumagapang (10–15 km/h), magbigay ng malaking espasyo nang hindi bumubusina nang malakas, at hintaying maitabi ng magsasaka ang mga kalabaw.",
                "s12_c" to "Mabilis na umarangkada sa siwang bago pa gumalaw ang pangalawang kalabaw.",
                "s12_d" to "Mag-flash nang mabilis ng high beam habang dumadaan sa bilis na 40 km/h."
            ),
            optionExplanationsFil = mapOf(
                "s12_a" to "Nagugulat sa malakas na busina ang mga kalabaw at baka, kaya maaari silang biglang sumugod diretso sa iyong sasakyan.",
                "s12_b" to "Ang dahan-dahang takbo (10–15 km/h) nang walang malakas na busina ay nakakatulong sa magsasaka na mailayo nang payapa at ligtas ang mga kalabaw.",
                "s12_c" to "Ang pagharurot malapit sa malaking hayop ay maaaring makagulat dito at magdulot ng matinding banggaan.",
                "s12_d" to "Masyadong mabilis ang 40 km/h sa makipot na kalsadang may hayop at maputik na shoulder."
            ),
            hazardIdentifiedFil = "Magsasakang may akay na dalawang kalabaw sa makipot na kalsada sa palayan kung saan nakatapak sa semento ang isang hayop.",
            safetyPrincipleFil = "R.A. 4136, Sec. 35(a) at Rural Road Courtesy — Dapat mag-ingat nang lubos ang mga driver kapag may mga alagang hayop sa kalsada sa kanayunan.",
            recommendedActionFil = "Huwag bumusina nang malakas sa tapat ng kalabaw o baka dahil natataranta ang mga ito at maaaring tumalon papunta mismo sa iyong daraanan.",
            legalReferenceFil = "R.A. 4136, Sec. 35(a) & Rural Road Right-of-Way Courtesy — Pag-iingat sa mga Hayop sa Kalsada sa Kanayunan."
        ),
        13 to LocalizedScenarioData(
            titleFil = "13 — Pagpasok at Pagbibigay-Daan sa Multi-Lane Rotonda",
            descriptionFil = "Papasok ka sa isang rotonda at balak lumabas sa ikatlong exit (pakaliwa). Sa loob ng rotonda, may isang sedan na umiikot na mula sa iyong kaliwa patungo sa iyong daraanan.",
            promptFil = "Ano ang tamang alituntunin sa pagpasok at paglabas sa rotonda?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Sedan na nasa loob na ng rotonda at paparating mula sa iyong kaliwa",
                "⚠️ Panganib 2: Salpukan sa paglabas kung maling linya ang ginamit sa ikatlong exit"
            ),
            optionDescriptionsFil = mapOf(
                "s13_a" to "Pumasok agad sa rotonda sa harap ng umiikot na sedan dahil nasa kanan ka naman.",
                "s13_b" to "Magbigay-daan sa entry line hanggang makalagpas ang umiikot na sedan, pumasok sa inner lane, at mag-signal pakanan bago lumabas.",
                "s13_c" to "Huminto sa loob mismo ng rotonda matapos makapasok upang padaanin ang ibang sasakyan.",
                "s13_d" to "Pumasok sa outer lane at tumawid sa lahat ng linya nang walang signal pagsapit sa ikatlong exit."
            ),
            optionExplanationsFil = mapOf(
                "s13_a" to "Sa rotonda, ang mga sasakyang umiikot na sa loob ang PALAGING may right-of-way kaysa sa mga papasok pa lamang.",
                "s13_b" to "Ang pagbibigay-daan sa umiikot na trapiko, paggamit ng inner lane para sa ikatlong exit, at pag-signal pakanan bago lumabas ay pagsunod sa LTO rotonda rules.",
                "s13_c" to "Ang paghinto sa loob ng umiikot na rotonda ay nagdudulot ng pagkabara at banggaan sa likod.",
                "s13_d" to "Ang pananatili sa outer lane hanggang ikatlong exit at biglang pagtawid nang walang signal ay sasalpok sa mga palabas mula sa inner lane."
            ),
            hazardIdentifiedFil = "Sasakyang umiikot na mula sa kaliwa sa loob ng multi-lane rotonda habang papunta ka sa ikatlong exit.",
            safetyPrincipleFil = "LTO Rotonda Traffic Rules — Ang mga sasakyang umiikot na sa loob ng rotonda ang palaging may right-of-way laban sa mga papasok pa lamang.",
            recommendedActionFil = "Palaging pagbigyan ang trapiko mula sa kaliwa bago pumasok sa rotonda, at buksan ang kanang signal pagkalagpas sa exit bago ang iyong lalabasan.",
            legalReferenceFil = "LTO Rotonda Traffic Rules — Prayoridad at Right-of-Way ng mga Sasakyang Nasa Loob na ng Rotonda."
        ),
        14 to LocalizedScenarioData(
            titleFil = "14 — Motorsiklong Sumisingit sa Blind Spot ('No-Zone') ng 10-Wheeler Truck",
            descriptionFil = "Nagmamaneho ka katabi ng isang 10-wheeler wing van papalapit sa makipot na tulay sa Dagami. Isang rider ng motorsiklo ang sumisingit sa pagitan ng iyong sasakyan at ng blind spot ng truck.",
            promptFil = "Paano mo aalisin ang delikadong pagkaipit (pinch point) bago umabot sa makipot na tulay?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Rider na sumisingit sa kanang 'No-Zone' blind spot ng 10-wheeler wing van",
                "⚠️ Panganib 2: Makipot na tulay sa Dagami sa unahan kung saan wala nang espasyo sa gilid"
            ),
            optionDescriptionsFil = mapOf(
                "s14_a" to "Bilisan upang isara ang puwang at pigilan ang motorsiklo na makasingit.",
                "s14_b" to "Dahan-dahang bitiwan ang silinyador, magpaiwan sa likod ng rear axle ng truck, at bigyan ng espasyo ang truck at motorsiklo na makatawid sa tulay.",
                "s14_c" to "Panatilihin ang eksaktong pantay na takbo sa tabi ng cab ng truck hanggang makatawid sa makipot na tulay.",
                "s14_d" to "Kumabig paakyat sa lakaran ng tao (pedestrian walkway) sa tulay upang iwasan ang motorsiklo."
            ),
            optionExplanationsFil = mapOf(
                "s14_a" to "Ang pagbilis upang ipitin ang sumisingit na motorsiklo sa tabi ng 10-wheeler bago ang tulay ay maaaring ikamatay ng rider.",
                "s14_b" to "Ang marahang pagbagal upang pumwesto sa likod ng truck ay agad na nag-aalis ng tatluhang pagkaipit bago pumasok sa makipot na tulay.",
                "s14_c" to "Mapanganib ang manatiling katabi sa blind spot ng malaking truck sa makipot na tulay dahil hindi kayo nakikita ng truck driver.",
                "s14_d" to "Ang pag-akyat sa bangketa ng tulay ay maglalagay sa panganib sa mga naglalakad at babangga sa barandilya ng tulay."
            ),
            hazardIdentifiedFil = "Motorsiklong sumisingit sa pagitan ng iyong kotse at kanang blind spot ng 10-wheeler wing van bago ang makipot na tulay.",
            safetyPrincipleFil = "R.A. 4136, Sec. 41 at Defensive Space Management — Huwag manatiling kaagapay sa blind spot ng malalaking commercial truck kung saan hindi kita ang maliliit na sasakyan.",
            recommendedActionFil = "Napakalawak ng blind spot sa kanang gilid ng malalaking truck. Ang pagpapaiwan nang 2 segundo ay ganap na nag-aalis ng panganib ng pagkaipit.",
            legalReferenceFil = "R.A. 4136, Sec. 41 & Defensive Space Management — Pag-iwas sa 'No-Zone' Blind Spot ng Malalaking Truck."
        ),
        15 to LocalizedScenarioData(
            titleFil = "15 — Tawag at Urgent Text sa Smartphone Habang Nasa Trapiko",
            descriptionFil = "Habang nagmamaneho sa mataong kalsada sa bilis na 35 km/h, paulit-ulit na nag-ring ang iyong smartphone sa passenger seat at may lumabas na urgent text message.",
            promptFil = "Ano ang tanging legal at ligtas na hakbang sa ilalim ng R.A. 10913?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Pagkaagaw ng atensyon at paningin mula sa tumutunog na cellphone",
                "⚠️ Panganib 2: Mataong trapiko sa 35 km/h kung saan ang 3 segundong pagtingin sa phone ay halos 30 metrong bulag na takbo"
            ),
            optionDescriptionsFil = mapOf(
                "s15_a" to "Damputin sandali ang phone gamit ang isang kamay upang basahin ang mensahe habang nagmamaneho sa kabilang kamay.",
                "s15_b" to "Maghintay hanggang makahinto sa red traffic light, saka hawakan ang phone upang mag-reply nang mabilis.",
                "s15_c" to "Huwag pansinin ang phone habang umaandar, tumabi nang ligtas sa legal na paradahan, at itaas ang parking brake bago ito tingnan.",
                "s15_d" to "Ilagay ang phone sa iyong kandungan at pasulyap-sulyap na tumingin sa pagitan ng trapiko."
            ),
            optionExplanationsFil = mapOf(
                "s15_a" to "Direktang paglabag sa R.A. 10913 ang paghawak at pagbasa ng cellphone habang umaandar.",
                "s15_b" to "Mahigpit ding ipinagbabawal ng R.A. 10913 ang paghawak o pag-text sa cellphone kahit pansamantalang nakahinto sa red traffic light.",
                "s15_c" to "Ang pagpaparada muna sa ligtas at legal na lugar nang naka-parking brake bago gamitin ang phone ay ganap na sumusunod sa R.A. 10913.",
                "s15_d" to "Ang pagsulyap sa kandungan ay nag-aalis ng iyong paningin sa kalsada at naglalagay sa panganib sa mga tumatawid."
            ),
            hazardIdentifiedFil = "Tumutunog na smartphone at urgent text message habang nagmamaneho sa 35 km/h sa mataong kalsada.",
            safetyPrincipleFil = "R.A. 10913 (Anti-Distracted Driving Act) — Mahigpit na ipinagbabawal ang paghawak o paggamit ng cellphone habang nagmamaneho o kahit nakahinto sa red light.",
            recommendedActionFil = "Sa bilis na 35 km/h, ang 3 segundong pagtingin sa text ay katumbas ng halos 30 metrong pagmamaneho nang nakapikit. Tumabi at pumarada muna nang ligtas.",
            legalReferenceFil = "R.A. 10913 (Anti-Distracted Driving Act) — Pagbabawal sa Paggamit ng Mobile Device Habang Nagmamaneho o Nasa Red Light."
        ),
        16 to LocalizedScenarioData(
            titleFil = "16 — Biglang Pagkawala ng Preno (Brake Fade) sa Matarik na Lusong",
            descriptionFil = "Pababa sa matarik na upland barangay road sa Dagami, inapakan mo ang brake pedal ngunit lumubog ito nang sagad nang walang preno habang bumibilis ang sasakyan patungo sa matalim na kurbada.",
            promptFil = "Anong emergency control sequence ang dapat mong gawin agad?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Ganap na pagkawala ng hydraulic brake pressure sa matarik na lusong",
                "⚠️ Panganib 2: Basang kurbada sa unahan na may 20% bawas sa kapit ng kalsada"
            ),
            optionDescriptionsFil = mapOf(
                "s16_a" to "Patayin agad ang ignition key upang huminto ang makina.",
                "s16_b" to "Bombahin nang mabilis ang brake pedal upang maibalik ang pressure, mag-downshift nang sunod-sunod sa mababang kambyo (L/2/1) para sa engine braking, buksan ang hazard lights, at dahan-dahang hilahin ang parking brake.",
                "s16_c" to "Hilahin nang buong lakas at biglaan ang mechanical handbrake pataas.",
                "s16_d" to "Ilagay ang kambyo sa Neutral (N) at hayaang gumulong hanggang pumatag ang kalsada."
            ),
            optionExplanationsFil = mapOf(
                "s16_a" to "Ang pagpatay ng ignition habang umaandar ay magla-lock sa manibela at mag-aalis ng power steering sa harap mismo ng kurbada.",
                "s16_b" to "Ang pagbomba sa pedal, pag-downshift sa L/2/1 para sa engine braking, pagbukas ng hazard lights, at marahang paggamit ng handbrake ang tamang paraan upang ligtas na mapabagal ang sasakyan.",
                "s16_c" to "Ang biglaang paghila ng handbrake ay magla-lock sa likurang gulong at magpapaikot sa sasakyan sa basang lusong.",
                "s16_d" to "Ang paglipat sa Neutral ay nag-aalis ng engine braking kaya lalong bibilis ang pagbulusok ng sasakyan pababa."
            ),
            hazardIdentifiedFil = "Biglang paglubog ng brake pedal nang walang preno habang bumubulusok sa matarik at basang upland road sa Dagami.",
            safetyPrincipleFil = "LTO Defensive Driving & Emergency Vehicle Control Protocol — Huwag papatayin ang ignition dahil magla-lock ang manibela, at huwag mag-Neutral upang mapanatili ang engine braking.",
            recommendedActionFil = "Huwag kailanman patayin ang susi habang umaandar! Gamitin ang pag-downshift sa mababang gear upang mapabagal ng makina ang sasakyan nang may kontrol sa manibela.",
            legalReferenceFil = "LTO Defensive Driving & Emergency Vehicle Control Protocol — Tamang Engine Braking at Pagkontrol Kapag Nawalan ng Preno."
        ),
        17 to LocalizedScenarioData(
            titleFil = "17 — Matinding Hydroplaning sa Binabahang Highway",
            descriptionFil = "Nagmamaneho ka sa bilis na 65 km/h sa gitna ng malakas na ulan nang tumama ang unahang gulong sa malalim na tubig-ulan. Biglang gumaan ang manibela at dumudulas ang unahan ng sasakyan patungo sa gilid.",
            promptFil = "Paano mo mababawi nang ligtas ang kontrol mula sa hydroplaning?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Paglutang ng unahang gulong sa tubig-ulan (35% bawas sa kapit at magaan na manibela)",
                "⚠️ Panganib 2: Matinding pag-ikot ng sasakyan kung biglang magpepreno o kakabig"
            ),
            optionDescriptionsFil = mapOf(
                "s17_a" to "Apakan nang mariin ang preno at biglang kabigin ang manibela pabalik sa gitna.",
                "s17_b" to "Dahan-dahang iangat nang buo ang paa sa silinyador nang hindi nagpepreno, hawakan nang tuwid at matatag ang manibela sa direksyong nais puntahan, at hintaying bumalik ang kapit ng gulong.",
                "s17_c" to "Dagdagan nang bahagya ang gas upang makalusot ang unahang gulong sa tubig.",
                "s17_d" to "Hilahin ang emergency parking brake upang mapigilan ang pagdulas ng likurang gulong."
            ),
            optionExplanationsFil = mapOf(
                "s17_a" to "Ang biglaang pagpreno at malakas na pagkabig habang lumulutang ang gulong ay magpapaikot nang marahas sa sasakyan pagbalik ng kapit sa aspalto.",
                "s17_b" to "Ang marahang pagbitaw sa gas nang walang preno habang tuwid ang manibela ay nagpapababa ng bilis upang muling lumapat nang ligtas ang gulong sa kalsada.",
                "s17_c" to "Ang pagdagdag ng bilis ay lalong nagpapalutang sa gulong sa ibabaw ng tubig (aquaplaning).",
                "s17_d" to "Ang paghila ng handbrake sa gitna ng hydroplaning ay agad na magpapa-fishtail at magpapaikot sa likuran ng kotse."
            ),
            hazardIdentifiedFil = "Paglutang ng unahang gulong (hydroplaning) sa nakaimbak na tubig-ulan sa bilis na 65 km/h.",
            safetyPrincipleFil = "R.A. 4136, Sec. 35(a) at Wet-Weather Skid Recovery Dynamics — Ang pagpreno o biglang pagkabig habang lumulutang sa tubig ang gulong ay sanhi ng pag-ikot ng sasakyan.",
            recommendedActionFil = "Nangyayari ang hydroplaning kapag hindi na kayang itapon ng gulong ang dami ng tubig. Ang marahang pagbitaw sa gas ang nagpapabalik ng kapit ng gulong sa semento.",
            legalReferenceFil = "R.A. 4136, Sec. 35(a) & Wet-Weather Skid Recovery Dynamics — Tamang Pagbawi ng Traksyon sa Hydroplaning."
        ),
        18 to LocalizedScenarioData(
            titleFil = "18 — Pagbibigay-Daan sa Code-3 Ambulance Bago ang Makipot na Tulay",
            descriptionFil = "20 metro ka na lang bago pumasok sa makipot na tulay sa gitna ng malakas na ulan nang may municipal ambulance na may sirena at kumikislap na ilaw ang mabilis na paparating sa iyong likuran.",
            promptFil = "Saan at paano ka dapat tumabi upang mabigyan ng pinakamabilis at ligtas na daan ang ambulansya?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mabilis na ambulansyang may sirena 20 metro bago ang makipot na tulay",
                "⚠️ Panganib 2: Malakas na ulan at basang aspalto na may 25% bawas sa traksyon"
            ),
            optionDescriptionsFil = mapOf(
                "s18_a" to "Huminto agad sa gitna mismo ng makipot na tulay.",
                "s18_b" to "Mag-signal pakanan, tumabi nang sagad sa malapad na shoulder BAGO ang bukana ng tulay, at ganap na huminto hanggang makalagpas ang ambulansya.",
                "s18_c" to "Bilisan sa 75 km/h patawid ng tulay sa unahan ng ambulansya, saka tumabi sa kabilang dulo.",
                "s18_d" to "Magpatuloy sa normal na takbo hanggang magsalita sa PA speaker ang ambulansya."
            ),
            optionExplanationsFil = mapOf(
                "s18_a" to "Ang paghinto sa loob ng makipot na tulay ay magsasara sa daraanan at magbibitag sa ambulansya.",
                "s18_b" to "Ang pagtabi at paghinto sa malapad na shoulder BAGO pumasok sa tulay ay nagbibigay ng maluwag at tuloy-tuloy na daan sa ambulansya ayon sa R.A. 4136, Sec. 49.",
                "s18_c" to "Mapanganib ang pagharurot nang 75 km/h sa gitna ng malakas na ulan gayong may 20 metro ka pa upang ligtas na tumabi bago ang tulay.",
                "s18_d" to "Labag sa R.A. 4136, Sec. 49 ang hindi agad pagbibigay-daan pagkarinig ng sirena at pagkakita sa umiilaw na beacon."
            ),
            hazardIdentifiedFil = "Code-3 municipal ambulance na paparating mula sa likuran 20 metro bago ang makipot na tulay sa gitna ng ulan.",
            safetyPrincipleFil = "R.A. 4136, Sec. 49 — Right-of-Way para sa Police, Fire, at Ambulance Vehicles: Dapat agad na tumabi sa pinakakanang gilid ng kalsada at huminto.",
            recommendedActionFil = "Huwag kailanman huminto sa loob ng tulay o intersection kung saan hindi makakalusot ang emergency vehicle—tumabi bago pumasok sa makipot na bahagi.",
            legalReferenceFil = "R.A. 4136, Sec. 49 — Agarang Pagtabi sa Kanan at Paghinto para sa mga Emergency Vehicles."
        ),
        19 to LocalizedScenarioData(
            titleFil = "19 — Kasalubong na Overloaded Truck na Sumakop sa Linya sa Blind Curve at Hamog",
            descriptionFil = "Sa pagliko sa matalim na blind curve sa makapal na hamog sa gabi, biglang lumitaw ang headlights ng isang overloaded na cargo truck na sumakop sa kalahati ng iyong linya.",
            promptFil = "Anong mabilis na pag-iwas ang pipigil sa head-on collision?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Overloaded cargo truck na sumakop sa kalahati ng iyong linya sa blind curve",
                "⚠️ Panganib 2: Makapal na hamog sa gabi at madulas na aspalto (30% bawas sa kapit)"
            ),
            optionDescriptionsFil = mapOf(
                "s19_a" to "Kumabig pakaliwa sa kabilang linya upang dumaan sa kabila ng cab ng truck.",
                "s19_b" to "Magpreno nang matatag sa tuwid na linya habang iginigiya ang sasakyan patungo sa kanang shoulder/escape space, at bumusina/mag-flash ng ilaw.",
                "s19_c" to "Manigas at manatili sa eksaktong gitna ng iyong linya sa pag-asang makakabalik agad ang mabigat na truck.",
                "s19_d" to "Bilisan upang makasingit bago pa lalong sumakop ang trailer ng truck."
            ),
            optionExplanationsFil = mapOf(
                "s19_a" to "Huwag kailanman kumabig pakaliwa sa kasalubong na linya dahil likas na babalik pakanan sa sarili niyang linya ang truck driver—tiyak ang head-on crash.",
                "s19_b" to "Ang matatag na pagpreno habang umiiwas patungo sa kanang escape shoulder at pagbibigay-babala sa busina/ilaw ang pinakaligtas na paraan upang maiwasan ang salpukan.",
                "s19_c" to "Ang mabigat at overloaded na truck sa madulas na kurbada ay hindi kayang bumalik agad sa linya sa isang iglap.",
                "s19_d" to "Ang pagbilis pasalubong sa sumasakop na trailer sa makapal na hamog ay magpapalala sa salpukan."
            ),
            hazardIdentifiedFil = "Overloaded na kasalubong na cargo truck na sumakop sa kalahati ng iyong linya sa blind curve sa makapal na hamog sa gabi.",
            safetyPrincipleFil = "R.A. 4136, Sec. 37 at Sec. 41(b) — Pananatili sa Kanang Bahagi at Kaligtasan sa Blind Curve: Huwag umiwas pakaliwa sa kasalubong na linya.",
            recommendedActionFil = "Gintong tuntunin sa pag-iwas sa head-on crash: 'Piliin ang kanang gilid, huwag kailanman ang kaliwang linya.' Mabagal makabawi ng direksyon ang mabibigat na truck.",
            legalReferenceFil = "R.A. 4136, Sec. 37 & Sec. 41(b) — Kaligtasan sa Blind Curve at Tamang Pag-iwas sa Kanan."
        ),
        20 to LocalizedScenarioData(
            titleFil = "20 — Pagsabog ng Unahang Gulong (Tire Blowout) sa Leyte Provincial Highway",
            descriptionFil = "Habang tumatakbo nang 70 km/h sa maluwag na highway, isang malakas na putok ang narinig mula sa unahang kaliwang gulong at biglang humila nang malakas pakaliwa ang manibela.",
            promptFil = "Ano ang tamang pagkontrol sa sasakyan kapag pumutok ang unahang gulong?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Malakas na paghila ng sasakyan pakaliwa patungo sa kasalubong dahil sa sumabog na unahang kaliwang gulong",
                "⚠️ Panganib 2: Panganib na bumaliktad (rollover) ang sasakyan kung biglang tatapakan ang preno sa 70 km/h"
            ),
            optionDescriptionsFil = mapOf(
                "s20_a" to "Apakan nang sagad ang preno agad-agad upang mapahinto ang kotse sa lalong madaling panahon.",
                "s20_b" to "Hawakan nang mahigpit ang manibela sa 9-at-3 gamit ang dalawang kamay, banayad na mag-counter-steer upang manatiling tuwid, dahan-dahang iangat ang paa sa silinyador (HUWAG magpreno nang malakas), at gumawi sa kanang shoulder kapag bumaba na sa 30 km/h ang bilis.",
                "s20_c" to "Kabigin nang bigla at matalim pakanan ang manibela upang labanan ang hatak.",
                "s20_d" to "Hilahin ang handbrake habang tumatakbo pa nang 70 km/h."
            ),
            optionExplanationsFil = mapOf(
                "s20_a" to "Ang biglaang pagpreno kapag sumabog ang unahang gulong ay naglilipat ng bigat sa bagsak na rim, na nagiging sanhi ng pagbaliktad o pag-ikot.",
                "s20_b" to "Ang matatag na hawak sa 9-at-3, banayad na pagtuwid, at dahan-dahang pagbitaw sa gas nang walang biglang preno ay nagpapanatili ng balanse hanggang ligtas na makatabi sa kanan.",
                "s20_c" to "Ang marahas na pagkabig pakanan ay magpapawala ng balanse sa sasakyan at magtatapon dito palabas ng highway.",
                "s20_d" to "Ang paghila ng handbrake sa 70 km/h habang sira ang unahang gulong ay magpapaikot nang marahas sa sasakyan."
            ),
            hazardIdentifiedFil = "Pagsabog ng unahang kaliwang gulong sa bilis na 70 km/h na humahatak nang malakas sa manibela pakaliwa.",
            safetyPrincipleFil = "LTO Emergency Vehicle Handling Standards — Ang biglang pagpreno sa front-tire blowout ay naglilipat ng bigat sa sira nang rim at nagdudulot ng pagbaliktad.",
            recommendedActionFil = "Kapag pumutok ang gulong, pigilan ang reflex na magpreno agad! Hayaang bumagal nang kusa ang sasakyan habang matatag na nakahawak sa manibela bago tumabi.",
            legalReferenceFil = "LTO Emergency Vehicle Handling Standards — Tamang Pagkontrol sa Sasakyan sa High-Speed Tire Blowout."
        )
    )

    fun getLocalizedScenario(scenario: SimulationScenario, isFilipino: Boolean): SimulationScenario {
        if (!isFilipino) return scenario
        val translation = scenarioTranslations[scenario.scenarioNumber]
            ?: Sim40Localization.translations[scenario.scenarioNumber]
            ?: return scenario

        val localizedOptions = scenario.options.map { option ->
            val descFil = translation.optionDescriptionsFil[option.id] ?: option.description
            val expFil = translation.optionExplanationsFil[option.id] ?: option.explanation
            option.copy(
                description = descFil,
                explanation = expFil,
                descriptionFil = descFil,
                explanationFil = expFil
            )
        }

        return scenario.copy(
            title = translation.titleFil.ifBlank { scenario.title },
            description = translation.descriptionFil.ifBlank { scenario.description },
            prompt = translation.promptFil.ifBlank { scenario.prompt },
            hazards = if (translation.hazardsFil.isNotEmpty()) translation.hazardsFil else scenario.hazards,
            options = localizedOptions,
            hazardIdentified = translation.hazardIdentifiedFil.ifBlank { scenario.hazardIdentified },
            safetyPrinciple = translation.safetyPrincipleFil.ifBlank { scenario.safetyPrinciple },
            recommendedAction = translation.recommendedActionFil.ifBlank { scenario.recommendedAction },
            legalReference = translation.legalReferenceFil.ifBlank { scenario.legalReference }
        )
    }
}
