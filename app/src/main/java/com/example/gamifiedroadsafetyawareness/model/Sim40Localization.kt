package com.example.gamifiedroadsafetyawareness.model

/**
 * Filipino / Tagalog localization for Simulation Scenarios 21–43 (Sim40Scenarios).
 */
internal object Sim40Localization {
    val translations: Map<Int, SimulationLocalization.LocalizedScenarioData> = mapOf(
        21 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "21 — Sagabal sa Kalsada",
            descriptionFil = "Nagmamaneho ka sa isang pangunahing kalsada nang mapansin mong may malaking sanga ng puno na humaharang sa iyong lane at may paparating na sasakyan sa kabilang lane.",
            promptFil = "Ano ang pinakaligtas na dapat gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Nakaharang na sanga sa iyong lane", "⚠️ Panganib 2: Paparating na sasakyan sa kabilang lane"),
            optionDescriptionsFil = mapOf(
                "s21_a" to "Magbawas ng bilis, huminto nang ligtas sa iyong lane, at maghintay hanggang makadaan ang paparating na sasakyan bago lumipat.",
                "s21_b" to "Agad na pumasok sa kabilang lane nang hindi humihinto upang lampasan ang sanga.",
                "s21_c" to "Bilisan ang takbo at sagasaan ang sanga upang hindi maantala.",
                "s21_d" to "Bumusina nang malakas at piliting umatras ang paparating na sasakyan."
            ),
            optionExplanationsFil = mapOf(
                "s21_a" to "Tama! Ang paghinto sa sariling lane at paghihintay na maging malinaw ang kabilang lane ay pumipigil sa head-on collision.",
                "s21_b" to "Mapanganib ang pagpasok sa kabilang lane habang may paparating na sasakyan.",
                "s21_c" to "Ang pagsagasa sa malaking sanga ay maaaring makasira sa sasakyan at magdulot ng pagkawala ng kontrol.",
                "s21_d" to "Hindi obligadong umatras ang paparating na sasakyan na nasa tamang lane."
            ),
            hazardIdentifiedFil = "Nakaharang na sanga ng puno sa lane habang may paparating na sasakyan sa kabilang direksyon.",
            safetyPrincipleFil = "Huwag kailanman pumasok sa kabilang lane hangga't hindi sigurado na ligtas at malinaw ang daan.",
            recommendedActionFil = "Huminto nang maayos sa iyong lane, buksan ang hazard lights kung kinakailangan, at lumipat lamang kapag malinaw ang kabilang lane."
        ),
        22 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "22 — Pagmamaneho nang Pagod o Inaantok",
            descriptionFil = "Ilang oras ka nang nagmamaneho sa provincial highway at nagsisimula nang bumigat ang iyong mga mata at bumabagal ang iyong reaksyon.",
            promptFil = "Ano ang pinakaligtas na hakbang?",
            hazardsFil = listOf("⚠️ Panganib 1: Matinding antok at pagod", "⚠️ Panganib 2: Mabagal na reaksyon sa kalsada"),
            optionDescriptionsFil = mapOf(
                "s22_a" to "Itabi ang sasakyan sa isang ligtas na lugar, magpahinga, o umidlip saglit bago magpatuloy.",
                "s22_b" to "Buksan ang radyo nang malakas at magmaneho nang mas mabilis upang makarating agad.",
                "s22_c" to "Buksan ang bintana at magpatuloy sa pagmamaneho kahit pumipikit na ang mga mata.",
                "s22_d" to "Uminom ng malamig na tubig habang nagmamaneho at huwag huminto."
            ),
            optionExplanationsFil = mapOf(
                "s22_a" to "Tama! Ang paghinto sa ligtas na lugar upang magpahinga ang tanging epektibong lunas sa antok sa pagmamaneho.",
                "s22_b" to "Ang pagmamaneho nang mabilis habang inaantok ay lubhang mapanganib.",
                "s22_c" to "Hindi sapat ang hangin sa bintana upang pigilan ang microsleep.",
                "s22_d" to "Ang pagtuloy sa pagmamaneho nang pagod ay maaaring mauwi sa malubhang aksidente."
            ),
            hazardIdentifiedFil = "Pagod at antok na nagpapabagal sa reaksyon at nagdudulot ng panganib ng microsleep.",
            safetyPrincipleFil = "Ang pagmamaneho nang inaantok ay kasing-mapanganib ng pagmamaneho nang lasing.",
            recommendedActionFil = "Tumabi sa ligtas na lugar, magpahinga ng 15–20 minuto, o magpalit ng driver."
        ),
        23 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "23 — Pagkilala sa Babalang Trapiko",
            descriptionFil = "Papalapit ka sa isang kurbada sa kalsada at nakita mo ang dilaw na babalang may larawan ng matarik na kurba at nakalagay na 30 km/h advisory speed.",
            promptFil = "Ano ang tamang tugon sa babalang ito?",
            hazardsFil = listOf("⚠️ Panganib 1: Matarik na kurba sa unahan", "⚠️ Panganib 2: Limitadong tanaw sa likod ng kurba"),
            optionDescriptionsFil = mapOf(
                "s23_a" to "Magbawas ng bilis sa 30 km/h o mas mababa bago pumasok sa kurba at manatili sa tamang lane.",
                "s23_b" to "Panatilihin ang 60 km/h dahil rekomendasyon lamang ang nakalagay na bilis.",
                "s23_c" to "Mag-overtake bago ang kurba upang hindi maabala ng mabagal na sasakyan.",
                "s23_d" to "Biglang pumreno sa gitna mismo ng kurba."
            ),
            optionExplanationsFil = mapOf(
                "s23_a" to "Tama! Ang pagbabawas ng bilis bago pumasok sa kurba ay nagpapanatili ng kapit ng gulong at kontrol sa sasakyan.",
                "s23_b" to "Ang mabilis na pagpasok sa matarik na kurba ay maaaring magdulot ng pagdulas o paglabas sa lane.",
                "s23_c" to "Bawal at napakadelikado ng pag-overtake malapit sa kurba.",
                "s23_d" to "Ang biglang pagpreno sa gitna ng kurba ay maaaring magpawala ng balanse ng sasakyan."
            ),
            hazardIdentifiedFil = "Matarik na kurba sa unahan na may babalang 30 km/h.",
            safetyPrincipleFil = "Magbawas ng bilis bago ang kurba, hindi habang nasa loob na ng kurba.",
            recommendedActionFil = "Sundin ang advisory speed na 30 km/h bago pumasok sa kurba."
        ),
        24 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "24 — Masalimuot na Sitwasyon sa Kalsada",
            descriptionFil = "Sa isang abalang kalsada sa bayan, may nakaparadang jeepney sa kanan, may batang naglalakad malapit sa bangketa, at may motorsiklong sumusunod sa likuran mo.",
            promptFil = "Ano ang pinakaligtas na desisyon?",
            hazardsFil = listOf("⚠️ Panganib 1: Nakaparadang jeepney na nakakaharang sa tanaw", "⚠️ Panganib 2: Bata malapit sa kalsada at motorsiklo sa likuran"),
            optionDescriptionsFil = mapOf(
                "s24_a" to "Magbawas ng bilis nang maaga, ihanda ang paa sa preno, tingnan ang salamin, at magbigay ng sapat na espasyo sa pagdaan.",
                "s24_b" to "Bilisan ang pagdaan bago pa tumawid ang bata.",
                "s24_c" to "Biglang huminto nang walang senyas sa gitna ng kalsada.",
                "s24_d" to "Lumipat sa kabilang lane nang hindi tumitingin sa motorsiklo sa likuran."
            ),
            optionExplanationsFil = mapOf(
                "s24_a" to "Tama! Ang pagbagal nang maaga at pagbabantay sa lahat ng direksyon ay nagbibigay ng oras para makaiwas sa anumang biglaang pangyayari.",
                "s24_b" to "Mapanganib ang pagbilis kapag may batang malapit sa kalsada.",
                "s24_c" to "Ang biglang paghinto ay maaaring maging sanhi ng pagbunggo ng motorsiklo sa likuran.",
                "s24_d" to "Dapat palaging tingnan ang salamin at blind spot bago lumipat ng lane."
            ),
            hazardIdentifiedFil = "Maraming sabay-sabay na panganib: nakaparadang jeepney, bata sa gilid, at motorsiklo sa likuran.",
            safetyPrincipleFil = "Sa masalimuot na sitwasyon, magbagal at magbigay ng sapat na espasyo sa lahat ng panig.",
            recommendedActionFil = "Bawasan ang bilis, bantayan ang bata at motorsiklo, at dumaan nang may ligtas na agwat."
        ),
        25 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "25 — Pagdaan sa Baha na Kalsada",
            descriptionFil = "Pagkatapos ng malakas na ulan, may bahagi ng kalsada na lubog sa baha at hindi mo makita ang lalim ng tubig o kung may lubak sa ilalim.",
            promptFil = "Ano ang tamang gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Hindi matiyak ang lalim ng baha", "⚠️ Panganib 2: Posibleng lubak at pagkawala ng kapit ng preno"),
            optionDescriptionsFil = mapOf(
                "s25_a" to "Huminto muna upang suriin ang lalim ng baha; kung ligtas dumaan, tumawid nang mabagal at tuloy-tuloy sa mababang gear.",
                "s25_b" to "Dumaan nang mabilis upang hindi mamatayan ng makina.",
                "s25_c" to "Sumunod nang dikit sa malaking truck sa harap.",
                "s25_d" to "Tumawid kahit umaabot na sa kalahati ng gulong o tambutso ang tubig."
            ),
            optionExplanationsFil = mapOf(
                "s25_a" to "Tama! Ang mabagal at tuloy-tuloy na pagtawid sa mababaw na baha ay pumipigil sa pagpasok ng tubig sa makina.",
                "s25_b" to "Ang mabilis na pagdaan sa baha ay nagtatalsik ng tubig sa makina at nagdudulot ng hydroplaning.",
                "s25_c" to "Ang pagdikit sa truck ay maaaring magdala ng alon ng tubig sa iyong sasakyan.",
                "s25_d" to "Huwag tumawid sa malalim na baha dahil maaaring matangay o masira ang sasakyan."
            ),
            hazardIdentifiedFil = "Bahang kalsada na hindi tiyak ang lalim at kondisyon ng ibabaw.",
            safetyPrincipleFil = "Kung hindi sigurado sa lalim ng baha, huwag sumugal—maghanap ng alternatibong daan.",
            recommendedActionFil = "Suriin ang lalim ng tubig at dumaan nang mabagal lamang kung ligtas."
        ),
        26 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "26 — Papalapit sa Tawiran ng Tren",
            descriptionFil = "Papalapit ka sa isang railway level crossing at nagsimulang mag-flash ang pulang ilaw at bumaba ang harang.",
            promptFil = "Ano ang dapat gawin ng driver?",
            hazardsFil = listOf("⚠️ Panganib 1: Paparating na tren", "⚠️ Panganib 2: Bumababang harang sa tawiran"),
            optionDescriptionsFil = mapOf(
                "s26_a" to "Ganap na huminto bago ang linya ng paghinto at maghintay hanggang makadaan ang tren at tumaas ang harang.",
                "s26_b" to "Bilisan ang pagtawid bago tuluyang bumaba ang harang.",
                "s26_c" to "Lumiko paikot sa harang dahil malayo pa ang tren.",
                "s26_d" to "Huminto sa ibabaw mismo ng riles."
            ),
            optionExplanationsFil = mapOf(
                "s26_a" to "Tama! Laging huminto nang ligtas bago ang riles kapag aktibo ang babala.",
                "s26_b" to "Lubhang mapanganib ang pakikipag-unahan sa tren.",
                "s26_c" to "Ang pag-iwas sa nakababang harang ay labag sa batas at nakamamatay.",
                "s26_d" to "Huwag kailanman huminto sa ibabaw ng riles ng tren."
            ),
            hazardIdentifiedFil = "Aktibong babala at bumababang harang sa tawiran ng tren.",
            safetyPrincipleFil = "Laging magbigay-daan sa tren; hindi ito makakahinto nang biglaan.",
            recommendedActionFil = "Huminto bago ang stop line at hintaying tuluyang maging ligtas ang tawiran."
        ),
        27 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "27 — Pagpasok sa Abalang Highway",
            descriptionFil = "Nasa acceleration lane ka at naghahandang pumasok sa isang abalang highway kung saan mabilis ang takbo ng mga sasakyan.",
            promptFil = "Ano ang tamang paraan ng pag-merge?",
            hazardsFil = listOf("⚠️ Panganib 1: Mabilis na daloy ng trapiko sa highway", "⚠️ Panganib 2: Blind spot sa gilid ng sasakyan"),
            optionDescriptionsFil = mapOf(
                "s27_a" to "Buksan ang turn signal, itugma ang bilis sa daloy ng trapiko, tingnan ang salamin at blind spot, at pumasok kapag may ligtas na puwang.",
                "s27_b" to "Huminto sa dulo ng acceleration lane at biglang pumasok.",
                "s27_c" to "Pumasok agad sa highway nang hindi nagbibigay ng senyas.",
                "s27_d" to "Pilitin ang mga sasakyan sa highway na magpreno para sa iyo."
            ),
            optionExplanationsFil = mapOf(
                "s27_a" to "Tama! Ang pagtutugma ng bilis at pagsuri sa blind spot ay nagsisiguro ng maayos at ligtas na pag-merge.",
                "s27_b" to "Ang paghinto sa dulo ng acceleration lane ay nagdudulot ng biglaang pagbagal at banggaan.",
                "s27_c" to "Kailangan ang turn signal upang malaman ng ibang driver ang iyong intensyon.",
                "s27_d" to "Ang mga sasakyang nasa highway ang may right-of-way."
            ),
            hazardIdentifiedFil = "Mabilis na trapiko sa highway habang pumapasok mula sa acceleration lane.",
            safetyPrincipleFil = "Itugma ang bilis sa trapiko ng highway at maghintay ng ligtas na puwang.",
            recommendedActionFil = "Mag-signal, suriin ang blind spot, at pumasok nang maayos."
        ),
        28 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "28 — Pakikibahagi ng Makipot na Kalsada sa Tricycle",
            descriptionFil = "Nagmamaneho ka sa makipot na barangay road at may mabagal na tricycle sa unahan mo habang may mga nakaparadang sasakyan sa gilid.",
            promptFil = "Ano ang pinakaligtas na gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Makipot na espasyo sa kalsada", "⚠️ Panganib 2: Biglang paghinto ng tricycle para sa pasahero"),
            optionDescriptionsFil = mapOf(
                "s28_a" to "Panatilihin ang ligtas na distansya sa likod ng tricycle at mag-overtake lamang kapag malawak at malinaw ang daan.",
                "s28_b" to "Bumusina nang tuloy-tuloy at pilitin ang paglusot kahit masikip.",
                "s28_c" to "Dumikit nang husto sa likuran ng tricycle.",
                "s28_d" to "Mag-overtake sa kanan malapit sa bangketa."
            ),
            optionExplanationsFil = mapOf(
                "s28_a" to "Tama! Ang pagbibigay ng sapat na distansya ay nagpoprotekta laban sa biglaang paghinto ng tricycle.",
                "s28_b" to "Ang pagpilit na lumusot sa makipot na kalsada ay maaaring makasagi ng tricycle o nakaparadang sasakyan.",
                "s28_c" to "Madalas huminto ang tricycle nang biglaan upang magsakay o magbaba ng pasahero.",
                "s28_d" to "Mapanganib ang pag-overtake sa kanan dahil maaaring may pasaherong bumaba."
            ),
            hazardIdentifiedFil = "Mabagal na tricycle sa makipot na kalsada na may limitadong espasyo.",
            safetyPrincipleFil = "Maghintay ng ligtas at maluwag na bahagi ng kalsada bago mag-overtake.",
            recommendedActionFil = "Magpanatili ng ligtas na agwat at huwag magmadali sa makipot na daan."
        ),
        29 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "29 — Konstruksyon sa Kalsada na May Flag Person",
            descriptionFil = "Papalapit ka sa isang road construction zone kung saan may flag person na nagtataas ng STOP sign upang patigilin ang iyong lane.",
            promptFil = "Ano ang dapat gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Mga manggagawa sa kalsada", "⚠️ Panganib 2: Isang lane lamang ang bukas sa trapiko"),
            optionDescriptionsFil = mapOf(
                "s29_a" to "Magbawas ng bilis at ganap na huminto ayon sa senyas ng flag person hanggang sa bigyan ka ng hudyat na umusad.",
                "s29_b" to "Lagpasan ang flag person dahil wala namang traffic light.",
                "s29_c" to "Magpatuloy sa pag-usad nang mabagal kahit nakataas ang STOP sign.",
                "s29_d" to "Bumusina upang paalisin ang flag person."
            ),
            optionExplanationsFil = mapOf(
                "s29_a" to "Tama! May kapangyarihan ang flag person na magpatigil ng trapiko para sa kaligtasan ng lahat.",
                "s29_b" to "Ang pagsuway sa flag person ay naglalagay sa panganib sa mga manggagawa at motorista.",
                "s29_c" to "Dapat ganap na huminto kapag nakataas ang STOP sign.",
                "s29_d" to "Sumunod nang maayos sa mga tagubilin sa construction zone."
            ),
            hazardIdentifiedFil = "Construction zone na may flag person na nagpapatigil ng trapiko.",
            safetyPrincipleFil = "Sundin ang mga senyas ng flag person sa mga lugar ng konstruksyon.",
            recommendedActionFil = "Huminto nang maayos at maghintay ng hudyat bago umusad."
        ),
        30 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "30 — Pagdaan sa Makipot na Tulay",
            descriptionFil = "Papalapit ka sa isang one-lane na tulay at may sasakyang nasa kabilang dulo na nauna nang pumasok sa tulay.",
            promptFil = "Ano ang tamang gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Makipot na tulay na pang-isang sasakyan lamang", "⚠️ Panganib 2: Paparating na sasakyang nasa tulay na"),
            optionDescriptionsFil = mapOf(
                "s30_a" to "Huminto bago ang tulay at magbigay-daan hanggang tuluyang makatawid ang sasakyang nauna.",
                "s30_b" to "Pumasok pa rin sa tulay at paatrasin ang kabilang sasakyan.",
                "s30_c" to "Bilisan ang takbo upang unahan siya sa gitna.",
                "s30_d" to "Huminto sa gitna mismo ng tulay."
            ),
            optionExplanationsFil = mapOf(
                "s30_a" to "Tama! Ang sasakyang nauna sa makipot na tulay ang may karapatan sa daan.",
                "s30_b" to "Magdudulot ito ng bara at panganib sa tulay.",
                "s30_c" to "Napakadelikado ng pakikipag-unahan sa one-lane bridge.",
                "s30_d" to "Huwag humarang sa daanan sa gitna ng tulay."
            ),
            hazardIdentifiedFil = "One-lane bridge na may sasakyang nauna nang pumasok mula sa kabilang dulo.",
            safetyPrincipleFil = "Magbigay-daan sa sasakyang nauna sa makipot na tulay.",
            recommendedActionFil = "Huminto bago pumasok sa tulay at hintaying makalabas ang kasalubong."
        ),
        31 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "31 — Pag-arangkada sa Matarik na Paahon",
            descriptionFil = "Huminto ka sa gitna ng isang matarik na paahong kalsada at may sasakyang nakatutok sa likuran mo.",
            promptFil = "Paano ka aarangkada nang hindi umaatras?",
            hazardsFil = listOf("⚠️ Panganib 1: Pag-atras ng sasakyan sa matarik na ahon", "⚠️ Panganib 2: Sasakyang nakatutok sa likuran"),
            optionDescriptionsFil = mapOf(
                "s31_a" to "Gamitin ang handbrake o hill-start technique, dahan-dahang ibigay ang gas, at bitawan ang handbrake kapag naramdamang umaabante na ang sasakyan.",
                "s31_b" to "Agad na bitawan ang preno bago pa umapak sa gas.",
                "s31_c" to "Umapak nang todo sa gas habang nakalagay sa neutral.",
                "s31_d" to "Hayaang umatras nang kaunti ang sasakyan bago umabante."
            ),
            optionExplanationsFil = mapOf(
                "s31_a" to "Tama! Pinipigilan ng handbrake ang pag-atras ng sasakyan habang lumilipat ang paa sa gas.",
                "s31_b" to "Aatras ang sasakyan at maaaring bumangga sa nasa likuran.",
                "s31_c" to "Hindi aandar ang sasakyan kung nasa neutral.",
                "s31_d" to "Delikado ang pag-atras lalo na kapag may nakatutok sa likuran."
            ),
            hazardIdentifiedFil = "Matarik na paahong kalsada na may sasakyan sa likuran.",
            safetyPrincipleFil = "Gamitin ang handbrake sa paahong pag-arangkada upang maiwasan ang pag-atras.",
            recommendedActionFil = "Panatilihin ang handbrake habang naghahanda ng gas at bitawan lamang kapag handa nang umusad."
        ),
        32 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "32 — Pagliko Pakaliwa sa Intersection na Walang Signal",
            descriptionFil = "Nasa intersection ka at nais mong lumiko pakaliwa, ngunit may mga paparating na sasakyan mula sa kabilang direksyon.",
            promptFil = "Ano ang tamang gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Paparating na trapiko mula sa kabilang direksyon", "⚠️ Panganib 2: Mga tumatawid sa gilid ng intersection"),
            optionDescriptionsFil = mapOf(
                "s32_a" to "Buksan ang left turn signal, huminto nang ligtas, magbigay-daan sa lahat ng paparating na sasakyan at pedestrian, at lumiko lamang kapag malinaw.",
                "s32_b" to "Lumiko agad bago pa makalapit ang paparating na sasakyan.",
                "s32_c" to "Lumiko nang walang turn signal upang hindi maabala.",
                "s32_d" to "Pilitin ang mga kasalubong na huminto para sa iyo."
            ),
            optionExplanationsFil = mapOf(
                "s32_a" to "Tama! Ang lumilikong sasakyan pakaliwa ay dapat magbigay-daan sa kasalubong na trapiko.",
                "s32_b" to "Maaaring magdulot ito ng malubhang T-bone o head-on collision.",
                "s32_c" to "Kailangan ang turn signal upang makapaghanda ang ibang motorista.",
                "s32_d" to "Ang mga dumidiretsong kasalubong ang may right-of-way."
            ),
            hazardIdentifiedFil = "Kasalubong na trapiko habang naghahandang lumiko pakaliwa.",
            safetyPrincipleFil = "Laging magbigay-daan sa kasalubong na sasakyan bago lumiko pakaliwa.",
            recommendedActionFil = "Mag-signal, maghintay ng ligtas na puwang, at lumiko nang maingat."
        ),
        33 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "33 — Biglang Pagbubukas ng Pinto ng Nakaparadang Sasakyan",
            descriptionFil = "Nagmamaneho ka sa gilid ng hanay ng mga nakaparadang sasakyan nang mapansin mong may tao sa loob ng isang kotse na maaaring magbukas ng pinto.",
            promptFil = "Ano ang pinakaligtas na hakbang?",
            hazardsFil = listOf("⚠️ Panganib 1: Biglang pagbukas ng pinto ng kotse", "⚠️ Panganib 2: Limitadong espasyo sa gilid"),
            optionDescriptionsFil = mapOf(
                "s33_a" to "Magbawas ng bilis, magbigay ng sapat na espasyo mula sa mga nakaparadang sasakyan, at maging handa sa paghinto.",
                "s33_b" to "Dumikit sa mga nakaparadang kotse at bilisan ang pagdaan.",
                "s33_c" to "Huwag pansinin ang mga nakaparadang sasakyan.",
                "s33_d" to "Biglang lumipat sa kabilang lane nang hindi tumitingin."
            ),
            optionExplanationsFil = mapOf(
                "s33_a" to "Tama! Ang pagbibigay ng 'door-zone' clearance ay pumipigil sa pagbangga sa biglang bumukas na pinto.",
                "s33_b" to "Ang pagdikit sa nakaparadang kotse ay nagpapataas ng panganib ng aksidente.",
                "s33_c" to "Palaging maging alerto sa mga taong nasa loob ng nakaparadang sasakyan.",
                "s33_d" to "Suriin muna ang salamin bago lumipat ng lane."
            ),
            hazardIdentifiedFil = "Posibleng biglaang pagbukas ng pinto mula sa nakaparadang sasakyan.",
            safetyPrincipleFil = "Magpanatili ng sapat na agwat mula sa mga nakaparadang sasakyan.",
            recommendedActionFil = "Magbagal at magbigay ng ligtas na espasyo sa pagdaan."
        ),
        34 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "34 — Gumagalaw na Kargamento Habang Nagmamaneho",
            descriptionFil = "Habang nagmamaneho, naramdaman mong gumalaw at hindi maayos ang pagkakatali ng kargamento sa likod ng sasakyan.",
            promptFil = "Ano ang dapat gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Hindi matatag na kargamento", "⚠️ Panganib 2: Pagkawala ng balanse o pagkahulog ng karga sa kalsada"),
            optionDescriptionsFil = mapOf(
                "s34_a" to "Mag-signal, tumabi sa isang ligtas na lugar, at ayusin o itali nang mahigpit ang kargamento bago magpatuloy.",
                "s34_b" to "Magpatuloy sa pagmamaneho hanggang makarating sa pupuntahan.",
                "s34_c" to "Bilisan ang takbo upang matapos agad ang biyahe.",
                "s34_d" to "Hayaan na lamang ang kargamento kung hindi pa naman nahuhulog."
            ),
            optionExplanationsFil = mapOf(
                "s34_a" to "Tama! Ang paghinto sa ligtas na lugar upang ayusin ang karga ay pumipigil sa aksidente sa ibang motorista.",
                "s34_b" to "Maaaring mahulog ang kargamento at makasakit o makasira ng ibang sasakyan.",
                "s34_c" to "Mas mabilis na mawawalan ng balanse ang karga sa mataas na bilis.",
                "s34_d" to "Responsibilidad ng driver na tiyaking ligtas ang lahat ng karga."
            ),
            hazardIdentifiedFil = "Gumagalaw at hindi maayos na nakataling kargamento.",
            safetyPrincipleFil = "Laging tiyakin na maayos at mahigpit ang pagkakatali ng kargamento.",
            recommendedActionFil = "Tumabi nang ligtas at ayusin ang pagkakatali bago bumiyahe muli."
        ),
        35 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "35 — Pagparada sa Pahilis o Dalusdos na Gilid ng Kalsada",
            descriptionFil = "Kailangan mong iparada ang sasakyan sa gilid ng isang kalsadang pababa ang dalusdos at may bangketa (curb).",
            promptFil = "Ano ang tamang paraan ng pagparada?",
            hazardsFil = listOf("⚠️ Panganib 1: Pag-usad o pagdulas ng sasakyan pababa", "⚠️ Panganib 2: Trapiko sa ibaba ng dalusdos"),
            optionDescriptionsFil = mapOf(
                "s35_a" to "Ipihit ang unahang gulong patungo sa bangketa (curb), ilagay sa Park o tamang gear, at hilahin nang mahigpit ang handbrake.",
                "s35_b" to "Iwanang tuwid ang gulong at huwag nang gumamit ng handbrake.",
                "s35_c" to "Ipihit ang gulong palabas sa gitna ng kalsada.",
                "s35_d" to "Ilagay sa Neutral at iasa lamang sa handbrake."
            ),
            optionExplanationsFil = mapOf(
                "s35_a" to "Tama! Kapag nakapihit sa bangketa ang gulong at naka-handbrake, hindi gugulong ang sasakyan pababa sa kalsada.",
                "s35_b" to "Maaaring gumulong ang sasakyan kapag bumigay o nakalimutan ang preno.",
                "s35_c" to "Kung nakapihit palabas, gugulong ang sasakyan patungo sa gitna ng kalsada.",
                "s35_d" to "Dapat parehong naka-Park/gear at handbrake kapag nakaparada sa dalusdos."
            ),
            hazardIdentifiedFil = "Pababa na dalusdos na maaaring magdulot ng pag-usad ng nakaparadang sasakyan.",
            safetyPrincipleFil = "Sa pababang parada, ipihit ang gulong patungo sa bangketa at gamitin ang handbrake.",
            recommendedActionFil = "Iposisyon ang gulong sa bangketa, ilagay sa Park/gear, at hilahin ang handbrake."
        ),
        36 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "36 — Papalapit sa Toll Plaza",
            descriptionFil = "Nagmamaneho ka sa expressway at papalapit na sa toll plaza kung saan maraming sasakyan ang pumipila at lumilipat ng lane.",
            promptFil = "Ano ang tamang gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Mga sasakyang lumilipat ng lane sa toll plaza", "⚠️ Panganib 2: Biglaang paghinto sa pila"),
            optionDescriptionsFil = mapOf(
                "s36_a" to "Magbawas ng bilis nang maaga, pumili ng tamang toll lane (RFID/Cash), at panatilihin ang ligtas na distansya.",
                "s36_b" to "Panatilihin ang mataas na bilis hanggang sa huling metro bago ang booth.",
                "s36_c" to "Biglang tumawid sa maraming lane upang humanap ng mas maikling pila.",
                "s36_d" to "Dumikit nang husto sa sasakyan sa harap."
            ),
            optionExplanationsFil = mapOf(
                "s36_a" to "Tama! Ang maagang pagbagal at pagpili ng lane ay pumipigil sa gitgitan at banggaan.",
                "s36_b" to "Delikado ang mabilis na paglapit sa mga nakapilang sasakyan.",
                "s36_c" to "Ang biglaang paglipat ng lane sa toll plaza ay madalas pagmulan ng side-swipe collision.",
                "s36_d" to "Magpanatili ng sapat na distansya sa pagpila."
            ),
            hazardIdentifiedFil = "Abalang toll plaza na may mga sasakyang pumipila at lumilipat ng lane.",
            safetyPrincipleFil = "Magbawas ng bilis nang maaga at pumili ng tamang lane bago makarating sa toll plaza.",
            recommendedActionFil = "Bawasan ang bilis, mag-signal kung lilipat, at pumila nang maayos."
        ),
        37 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "37 — Pagpasok sa Rampa ng Ferry (RoRo)",
            descriptionFil = "Nasa pantalan ka at inihahanda ang sasakyan upang pumasok sa metal na rampa ng ferry habang may tauhang nag-aakay.",
            promptFil = "Ano ang tamang gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Madulas at makipot na metal ramp", "⚠️ Panganib 2: Galaw ng alon at tauhan sa pantalan"),
            optionDescriptionsFil = mapOf(
                "s37_a" to "Sumunod sa senyas ng tauhan, pumasok nang napakabagal at tuwid, at panatilihing kontrolado ang sasakyan.",
                "s37_b" to "Bumwelo nang mabilis upang madaling makaakyat sa rampa.",
                "s37_c" to "Huwag pansinin ang nag-aakay na tauhan.",
                "s37_d" to "Biglang pumreno o kumabig nang marahas sa gitna ng basang metal ramp."
            ),
            optionExplanationsFil = mapOf(
                "s37_a" to "Tama! Ang mabagal at kontroladong pagpasok ayon sa gabay ng tauhan ang pinakaligtas sa rampa ng ferry.",
                "s37_b" to "Ang pagbwelo ay maaaring magdulot ng pagdulas o pagbangga sa loob ng barko.",
                "s37_c" to "Ang tauhan sa pantalan ang nakakakita ng tamang espasyo at galaw ng rampa.",
                "s37_d" to "Madulas ang basang metal kaya iwasan ang marahas na pagpreno o pagkabig."
            ),
            hazardIdentifiedFil = "Makipot at madulas na rampa ng ferry na may nag-aakay na tauhan.",
            safetyPrincipleFil = "Magmaneho nang mabagal at sundin ang marshaller sa pagpasok sa ferry.",
            recommendedActionFil = "Sundin ang senyas ng tauhan at pumasok nang banayad."
        ),
        38 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "38 — Papalapit sa Kalsadang May Buhangin o Maluwag na Graba",
            descriptionFil = "Nagmamaneho ka sa provincial road at napansin mong may bahagi ng kalsada na natatakpan ng maluwag na graba (loose gravel).",
            promptFil = "Ano ang tamang gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Mababang kapit ng gulong sa graba", "⚠️ Panganib 2: Posibleng pagdulas kapag biglang pumreno"),
            optionDescriptionsFil = mapOf(
                "s38_a" to "Magbawas ng bilis bago makarating sa graba, hawakan nang matatag ang manibela, at iwasan ang biglang pagpreno o pagliko.",
                "s38_b" to "Biglang pumreno nang malakas pagtuntong sa graba.",
                "s38_c" to "Panatilihin ang mataas na bilis upang mabilis makalagpas.",
                "s38_d" to "Kumabig nang marahas upang iwasan ang graba sa huling segundo."
            ),
            optionExplanationsFil = mapOf(
                "s38_a" to "Tama! Ang banayad na pagbagal at matatag na paghawak sa manibela ay nagpapanatili ng kontrol sa maluwag na graba.",
                "s38_b" to "Ang biglang pagpreno sa graba ay nagdudulot ng pagdulas (skidding).",
                "s38_c" to "Mawawalan ng kapit ang gulong sa mataas na bilis.",
                "s38_d" to "Ang marahas na pagkabig sa graba ay maaaring magpaikot sa sasakyan."
            ),
            hazardIdentifiedFil = "Maluwag na graba sa kalsada na nagpapababa sa kapit ng gulong.",
            safetyPrincipleFil = "Iwasan ang biglang pagpreno at marahas na pagliko sa mga kalsadang may graba.",
            recommendedActionFil = "Magbagal bago pumasok sa graba at panatilihing tuwid at banayad ang pagmamaneho."
        ),
        39 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "39 — Maraming Sabay-sabay na Panganib sa Abalang Barangay Intersection",
            descriptionFil = "Papalapit ka sa isang abalang barangay intersection kung saan may nakaparadang tricycle, may mga batang tumatawid, at may motorsiklong papalabas mula sa kanto.",
            promptFil = "Ano ang pinakaligtas na hakbang?",
            hazardsFil = listOf("⚠️ Panganib 1: Mga batang tumatawid", "⚠️ Panganib 2: Motorsiklong papalabas at nakaparadang tricycle"),
            optionDescriptionsFil = mapOf(
                "s39_a" to "Magbawas ng bilis nang malaki o huminto, suriin ang lahat ng direksyon, magbigay-daan sa mga bata, at umusad lamang kapag malinaw.",
                "s39_b" to "Bumusina nang malakas at panatilihin ang bilis upang makadaan agad.",
                "s39_c" to "Umiwas pakaliwa papunta sa kabilang lane nang hindi tumitingin.",
                "s39_d" to "Magtuon lamang ng pansin sa motorsiklo at huwag pansinin ang bangketa."
            ),
            optionExplanationsFil = mapOf(
                "s39_a" to "Tama! Sa intersection na maraming sabay-sabay na panganib, ang pagbagal o paghinto ang pinakaligtas na desisyon.",
                "s39_b" to "Hindi sapat ang pagbusina upang matiyak ang kaligtasan ng mga bata.",
                "s39_c" to "Ang pagpasok sa kabilang lane ay maaaring magdulot ng head-on collision.",
                "s39_d" to "Dapat suriin ang buong paligid kasama ang mga tumatawid."
            ),
            hazardIdentifiedFil = "Mga batang tumatawid, motorsiklo sa kanto, at nakaparadang tricycle sa intersection.",
            safetyPrincipleFil = "Kapag maraming sabay-sabay na panganib, magbagal o huminto at magbigay-daan.",
            recommendedActionFil = "Huminto nang ligtas para sa mga tumatawid at bantayan ang motorsiklo bago umusad."
        ),
        40 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "40 — Blind Spot ng Motorsiklo",
            descriptionFil = "Nais mong lumipat sa kaliwang lane, ngunit may motorsiklong bumibiyahe sa iyong rear-left blind spot na hindi agad kita sa side mirror.",
            promptFil = "Ano ang tamang gawin bago lumipat ng lane?",
            hazardsFil = listOf("⚠️ Panganib 1: Motorsiklo sa rear-left blind spot", "⚠️ Panganib 2: Posibleng side-swipe collision"),
            optionDescriptionsFil = mapOf(
                "s40_a" to "Mag-signal, tingnan ang side mirror, magsagawa ng shoulder check, manatili sa iyong lane hanggang makadaan ang motorsiklo, at lumipat lamang kapag ligtas.",
                "s40_b" to "Lumipat agad pagkatapos tingnan ang rearview mirror lamang.",
                "s40_c" to "Mag-signal at kumabig agad dahil walang nakikita sa harap.",
                "s40_d" to "Bilisan at gitgitin ang motorsiklo."
            ),
            optionExplanationsFil = mapOf(
                "s40_a" to "Tama! Ang shoulder check ay nakakakita ng motorsiklong nasa blind spot upang maiwasan ang side-swipe.",
                "s40_b" to "Hindi nakikita ng salamin lamang ang lahat ng nasa blind spot.",
                "s40_c" to "Ang paglipat nang walang shoulder check ay maaaring makabangga ng motorsiklo.",
                "s40_d" to "Laging magbigay ng ligtas na espasyo sa mga motorsiklo."
            ),
            hazardIdentifiedFil = "Motorsiklong nasa rear-left blind spot ng sasakyan.",
            safetyPrincipleFil = "Palaging magsagawa ng shoulder check bago lumipat ng lane.",
            recommendedActionFil = "Manatili sa lane, hayaang makadaan ang motorsiklo, at suriin muli bago lumipat."
        ),
        41 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "41 — Pakikibahagi sa Trapiko ng Motorsiklo",
            descriptionFil = "Nagmamaneho ka sa mabagal na trapiko at maraming motorsiklo ang dumadaan sa pagitan ng mga lane sa magkabilang gilid mo.",
            promptFil = "Ano ang tamang gawin?",
            hazardsFil = listOf("⚠️ Panganib 1: Mga motorsiklong dumadaan sa gilid", "⚠️ Panganib 2: Biglaang paglapit sa blind spot"),
            optionDescriptionsFil = mapOf(
                "s41_a" to "Manatili sa gitna ng iyong lane, suriin palagi ang mga side mirror bago gumalaw o lumiko, at magbigay ng malinaw na turn signal.",
                "s41_b" to "Iharang ang sasakyan sa gitna ng dalawang lane upang hindi makadaan ang mga motorsiklo.",
                "s41_c" to "Biglang lumipat ng lane nang walang signal.",
                "s41_d" to "Buksan ang pinto ng sasakyan habang nakahinto sa trapiko."
            ),
            optionExplanationsFil = mapOf(
                "s41_a" to "Tama! Ang pananatili sa lane at paggamit ng signal at salamin ay nagpapanatiling ligtas sa lahat.",
                "s41_b" to "Ang pagharang sa lane ay mapanganib at nagdudulot ng alitan sa kalsada.",
                "s41_c" to "Ang biglaang paglipat nang walang signal ay maaaring makasagi ng motorsiklo.",
                "s41_d" to "Huwag magbukas ng pinto nang hindi tinitingnan ang mga dumaraang motorsiklo."
            ),
            hazardIdentifiedFil = "Mga motorsiklong sumisingit sa gilid ng mga lane sa mabagal na trapiko.",
            safetyPrincipleFil = "Maging mahuhulaan sa kalsada: manatili sa lane at gumamit ng signal.",
            recommendedActionFil = "Panatilihin ang tamang posisyon sa lane at laging suriin ang mga salamin."
        ),
        42 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "42 — Salubungan o Conflict sa Intersection",
            descriptionFil = "Papalapit ka sa isang intersection na walang traffic light at may isa pang sasakyang paparating mula sa iyong kanan sa parehong oras.",
            promptFil = "Ano ang tamang tuntunin sa right-of-way?",
            hazardsFil = listOf("⚠️ Panganib 1: Sasakyang paparating mula sa kanan", "⚠️ Panganib 2: Walang traffic light sa intersection"),
            optionDescriptionsFil = mapOf(
                "s42_a" to "Magbawas ng bilis at magbigay-daan sa sasakyang nasa iyong kanan bago pumasok sa intersection.",
                "s42_b" to "Bilisan ang takbo upang maunahan ang sasakyan sa kanan.",
                "s42_c" to "Bumusina at dumaan nang sabay.",
                "s42_d" to "Ipilit ang right-of-way dahil mas malaki ang iyong sasakyan."
            ),
            optionExplanationsFil = mapOf(
                "s42_a" to "Tama! Sa intersection na walang signal, magbigay-daan sa sasakyang nasa iyong kanan.",
                "s42_b" to "Ang pakikipag-unahan sa intersection ay nagdudulot ng T-bone collision.",
                "s42_c" to "Hindi maaaring sabay pumasok ang dalawang sasakyang nagkakasalubong.",
                "s42_d" to "Walang kinalaman ang laki ng sasakyan sa batas ng right-of-way."
            ),
            hazardIdentifiedFil = "Intersection na walang signal na may kasabay na sasakyan mula sa kanan.",
            safetyPrincipleFil = "Sa intersection na walang traffic light, magbigay-daan sa sasakyang nasa kanan.",
            recommendedActionFil = "Magbagal, magbigay-daan sa sasakyan sa kanan, at umusad lamang kapag ligtas."
        ),
        43 to SimulationLocalization.LocalizedScenarioData(
            titleFil = "43 — Pag-iwas sa Sasakyang Counterflow (Wrong-Way)",
            descriptionFil = "Nagmamaneho ka sa tamang lane nang biglang may sasakyang nag-counterflow at direktang paparating sa iyong lane.",
            promptFil = "Ano ang pinakaligtas na reaksyon?",
            hazardsFil = listOf("⚠️ Panganib 1: Sasakyang nag-counterflow sa iyong lane", "⚠️ Panganib 2: Panganib ng head-on collision"),
            optionDescriptionsFil = mapOf(
                "s43_a" to "Magbawas agad ng bilis, mag-flash ng headlights at bumusina upang magbigay-babala, at lumihis nang ligtas pakanan patungo sa shoulder.",
                "s43_b" to "Manatili sa lane at makipagmatigan upang turuan siya ng leksyon.",
                "s43_c" to "Kumabig pakaliwa papunta sa kabilang lane.",
                "s43_d" to "Bilisan ang takbo upang salubungin ang sasakyan."
            ),
            optionExplanationsFil = mapOf(
                "s43_a" to "Tama! Ang pagbagal, pagbibigay-babala, at paglihis pakanan sa shoulder ay umiiwas sa head-on collision.",
                "s43_b" to "Ang pakikipagmatigan ay maaaring mauwi sa nakamamatay na banggaan.",
                "s43_c" to "Ang pagkabig pakaliwa ay maaaring makasalubong ng isa pang sasakyan o bumangga sa bumabalik na driver.",
                "s43_d" to "Laging magbawas ng bilis upang mabawasan ang lakas ng posibleng banggaan."
            ),
            hazardIdentifiedFil = "Sasakyang nag-counterflow na direktang paparating sa iyong lane.",
            safetyPrincipleFil = "Magbagal, magbigay-babala, at lumihis pakanan sa shoulder upang makaiwas sa head-on collision.",
            recommendedActionFil = "Pumreno nang kontrolado at tumabi sa kanang shoulder."
        )
    )
}
