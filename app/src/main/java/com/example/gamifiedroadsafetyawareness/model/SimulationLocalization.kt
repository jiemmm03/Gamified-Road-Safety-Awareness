package com.example.gamifiedroadsafetyawareness.model

/**
 * Complete, High-Quality Filipino / Tagalog Translations for all 20 RoadSafe AI Driving Simulation Scenarios.
 *
 * Covers scenarios 01 through 20 with precise situation descriptions, prompts, all 4 options,
 * explanations of risk and safety, hazard identifiers, safety principles, and recommended actions.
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
            titleFil = "01 — Tawiran ng Tao (Pedestrian Crossing)",
            descriptionFil = "Nagmamaneho ka nang 35 km/h sa isang karaniwang lansangan sa lungsod. Sa unahan, may nakitang markadong tawiran (zebra crossing) at may mga taong nakatayo sa bangketa na handang tumawid.",
            promptFil = "Ano ang pinakaligtas at naaayon sa batas na dapat gawin?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mga taong handang tumawid sa zebra crossing",
                "⚠️ Panganib 2: Daloy ng trapiko na nangangailangan ng malinaw na senyas"
            ),
            optionDescriptionsFil = mapOf(
                "s01_a" to "Bilisan nang bahagya ang takbo upang makalagpas bago pa man makatapak sa kalsada ang mga tao.",
                "s01_b" to "Bumusina nang paulit-ulit at magpatuloy sa pagmamaneho sa parehong bilis.",
                "s01_c" to "Magdahan-dahan sa pagpreno, ganap na huminto bago ang stop line, at magbigay-daan sa mga tumatawid.",
                "s01_d" to "Lumipat sa kabilang linya upang iwasan ang tawiran nang hindi humihinto."
            ),
            optionExplanationsFil = mapOf(
                "s01_a" to "Ang pagbilis sa tapat ng tawiran ay direktang naglalagay sa panganib sa mga tao at labag sa R.A. 4136.",
                "s01_b" to "Ang pagbusina ay hindi nagbibigay ng karapatan sa driver. Ang mga naglalakad sa zebra crossing ang may prayoridad.",
                "s01_c" to "Ang maagang pagbagal at pagbibigay-daan ay nagbibigay ng ligtas na tawiran at nag-aalis ng panganib sa banggaan.",
                "s01_d" to "Ang pagkabig sa kasalubong na linya ay lumilikha ng matinding panganib ng salpukan ng mga sasakyan."
            ),
            hazardIdentifiedFil = "Mga taong tumatawid sa markadong tawiran na maaaring biglang gumalaw.",
            safetyPrincipleFil = "R.A. 4136 — Ganap na tungkulin ng driver na magbigay-daan sa mga naglalakad sa markadong tawiran.",
            recommendedActionFil = "Bitiwan ang silinyador, dahan-dahang tapakan ang preno bago ang puting linya, at maghintay hanggang makatawid nang buo ang mga tao.",
            legalReferenceFil = "R.A. 4136 Artikulo III Seksyon 42(c)"
        ),
        2 to LocalizedScenarioData(
            titleFil = "02 — Pagpapalit ng Ilaw-Trapiko",
            descriptionFil = "Papalapit ka sa isang interseksyon nang 40 km/h, humigit-kumulang 35 metro ang layo. Ang ilaw-trapiko ay biglang nagpalit mula berde patungong dilaw (amber).",
            promptFil = "Ano ang pinakaligtas at naaayon sa batas na desisyon?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Paparating na pulang ilaw",
                "⚠️ Panganib 2: Mga sasakyan sa kabilang kalsada na naghahandang umabante"
            ),
            optionDescriptionsFil = mapOf(
                "s02_a" to "Bilisan agad ang takbo upang maunahan ang pulang ilaw bago ito magbago.",
                "s02_b" to "Tumingin sa rearview mirror at magpreno nang kontrolado upang huminto bago ang stop line.",
                "s02_c" to "Biglang apakan ang emergency brake nang hindi tinitingnan ang sumusunod na sasakyan.",
                "s02_d" to "Bumusina at dumiretso sa interseksyon nang hindi nagbabawas ng bilis."
            ),
            optionExplanationsFil = mapOf(
                "s02_a" to "Ang pagbilis sa dilaw na ilaw ay karaniwang nagdudulot ng T-bone collision habang umaabante ang kabilang trapiko.",
                "s02_b" to "Ang dilaw ay babala na maghandang huminto kung ligtas itong magagawa. Sa 35m at 40 km/h, ligtas ang kontroladong paghinto.",
                "s02_c" to "Ang biglaang pagpreno nang walang pagsusuri sa salamin ay maaaring maging sanhi ng pagkakabangga sa likod.",
                "s02_d" to "Ang pagbalewala sa dilaw na ilaw ay isang paglabag sa batas trapiko at nagdudulot ng aksidente."
            ),
            hazardIdentifiedFil = "Dilemma zone sa interseksyon at panganib ng maagang pag-usad ng kabilang linya.",
            safetyPrincipleFil = "Ang dilaw na ilaw ay hudyat upang maghandang huminto, hindi hudyat upang bilisan ang takbo.",
            recommendedActionFil = "Suriin ang salamin sa likod, magpreno nang banayad, at huminto bago ang stop line.",
            legalReferenceFil = "R.A. 4136 Seksyon 52 at DPWH Pamantayan sa Ilaw-Trapiko"
        ),
        3 to LocalizedScenarioData(
            titleFil = "03 — Motorsiklo sa Blind Spot",
            descriptionFil = "Plano mong lumipat sa kaliwang linya. Mukhang malinis ang iyong rearview at side mirror, ngunit nang lumingon ka sa balikat, may nakita kang motorsiklo sa iyong blind spot sa gawing likod.",
            promptFil = "Ano ang dapat mong gawin bago magsimulang lumipat ng linya?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Motorsiklong nakakubli sa rear-quarter blind zone",
                "⚠️ Panganib 2: Mabilis na paglapit ng mga sasakyang may dalawang gulong"
            ),
            optionDescriptionsFil = mapOf(
                "s03_a" to "Magpatuloy sa mabilis na paglipat dahil nakabukas na naman ang iyong turn signal.",
                "s03_b" to "Manatili sa kasalukuyang linya, panatilihin ang bilis, hayaang makalagpas ang motorsiklo, at sumuri muli bago lumipat.",
                "s03_c" to "Biglang magpreno sa linya upang pilitin ang rider na maunang mag-overtake.",
                "s03_d" to "Bumusina at dahan-dahang gumawi pakaliwa upang piliting magbigay ang rider."
            ),
            optionExplanationsFil = mapOf(
                "s03_a" to "Ang signal ay pahiwatig lamang ng layunin, hindi karapatan sa daan. Ang pagkabig sa blind spot ay sanhi ng side-swipe.",
                "s03_b" to "Ang pananatili sa linya hanggang sa matiyak na malinis ang blind spot ay pumipigil sa nakamamatay na banggaan.",
                "s03_c" to "Ang biglaang pagpreno sa bukas na kalsada ay lumilikha ng gulo at panganib sa mga kasunod na sasakyan.",
                "s03_d" to "Ang pamimilit sumiksik sa mga rider ay marahas na pagmamaneho at mapanganib sa buhay."
            ),
            hazardIdentifiedFil = "Motorsiklong bumibiyahe sa lateral blind zone ng sasakyan.",
            safetyPrincipleFil = "Mirror-Signal-Shoulder Check (MSM / SMOG) — Palaging magsagawa ng physical head check bago lumipat ng linya.",
            recommendedActionFil = "Manatili sa kasalukuyang linya, hayaang makalagpas ang rider, sumilip muli sa balikat, at saka lumipat nang banayad.",
            legalReferenceFil = "LTO Kautusan AHS-2008-015 at R.A. 4136 Seksyon 39"
        ),
        4 to LocalizedScenarioData(
            titleFil = "04 — Biglang Pagpreno ng Nasa Harap",
            descriptionFil = "Bumibiyahe ka nang 50 km/h sa pambansang lansangan habang nagpapanatili ng 3 segundong agwat. Ang sasakyan sa iyong unahan ay biglang nagpreno nang mariin at umilaw ang brake lights nito.",
            promptFil = "Ano ang iyong pinakaligtas at kagyat na aksyon?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mabilis na pagbagal ng sasakyan sa unahan",
                "⚠️ Panganib 2: Panganib ng banggaan mula sa sumusunod na trapiko"
            ),
            optionDescriptionsFil = mapOf(
                "s04_a" to "Mariin ngunit kontroladong magpreno nang deretso sa iyong linya habang sumusulyap sa rearview mirror.",
                "s04_b" to "Agad na kumabig sa shoulder ng kalsada nang hindi tinitingnan kung may tao o sagabal.",
                "s04_c" to "Kumabig sa kasalubong na linya upang iwasan ang pagpreno.",
                "s04_d" to "Bahagyang tapakan ang preno at mag-flash ng high beam sa pag-asang aabante ang sasakyan sa harap."
            ),
            optionExplanationsFil = mapOf(
                "s04_a" to "Ang 3-segundong agwat ay nagbibigay-daan sa kontroladong paghinto nang deretso nang hindi nawawalan ng balanse.",
                "s04_b" to "Ang biglaang pagkabig sa tabi ay may panganib na makabangga ng tao, mahulog sa kanal, o tumama sa nakaparadang traysikel.",
                "s04_c" to "Ang pagpunta sa kabilang linya ay may pinakamataas na panganib ng nakamamatay na salpukang head-on.",
                "s04_d" to "Ang pag-aatubiling magpreno nang buo kapag huminto ang nasa harap ay tiyak na magbubunga ng banggaan sa likod."
            ),
            hazardIdentifiedFil = "Emergency braking ng sasakyan sa harap na nangangailangan ng mabilis at kontroladong pagbagal.",
            safetyPrincipleFil = "3-Second Following Distance Rule at Controlled Threshold Braking.",
            recommendedActionFil = "Tapakan ang preno nang mariin at deretso, panatilihing tuwid ang manibela, at mag-hazard lights kung ganap na hihinto.",
            legalReferenceFil = "R.A. 4136 Artikulo III Seksyon 44"
        ),
        5 to LocalizedScenarioData(
            titleFil = "05 — Malakas na Ulan at Bawas na Kapit",
            descriptionFil = "Biglang bumuhos ang malakas na ulan. Bumababa ang kapit ng gulong nang 40%, lumalabo ang paningin sa daan, at mabilis na tumatakbo ang wipers.",
            promptFil = "Anong mga pagbabago sa pagmamaneho ang dapat mong gawin?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Panganib ng hydroplaning sa mga naipong tubig sa aspalto",
                "⚠️ Panganib 2: Bawas na paningin at mas mahabang distansya sa pagpreno"
            ),
            optionDescriptionsFil = mapOf(
                "s05_a" to "Buksan ang hazard lights at magpatuloy sa normal na bilis sa highway.",
                "s05_b" to "Bawasan ang bilis nang 20-30%, doblehin ang following distance, buksan ang low-beam headlights, at iwasan ang biglaang pagkabig.",
                "s05_c" to "Mag-high beam at tumutok sa likod ng sasakyan sa harap upang sundan ang bakas ng gulong nito.",
                "s05_d" to "Biglang magpreno tuwing papasok ang gulong sa mga lubak na may naipong tubig."
            ),
            optionExplanationsFil = mapOf(
                "s05_a" to "Ang hazard lights habang umaandar ay nakakalito sa kapwa driver at sumisira sa gamit ng turn signal.",
                "s05_b" to "Ang mas mabagal na takbo at dagdag na distansya ay pumipigil sa hydroplaning at nagbibigay ng ligtas na pagpreno.",
                "s05_c" to "Ang high beam sa ulan ay nagdudulot ng nakasisilaw na puting glare pabalik sa mata ng driver.",
                "s05_d" to "Ang biglang pagpreno sa ibabaw ng tubig ay nagla-lock sa gulong at nagpapasimula ng agarang dulas."
            ),
            hazardIdentifiedFil = "Bawas na traksyon ng gulong at limitadong paningin dulot ng malakas na ulan.",
            safetyPrincipleFil = "Iangkop ang bilis ayon sa kondisyon ng panahon; gumamit ng low beams sa halip na hazard lights.",
            recommendedActionFil = "Magbawas ng takbo, buksan ang low beams, palawakin ang agwat sa 5-6 segundo, at magpreno nang banayad.",
            legalReferenceFil = "R.A. 4136 Artikulo I Seksyon 35"
        ),
        6 to LocalizedScenarioData(
            titleFil = "06 — Sagabal sa Kalsada",
            descriptionFil = "May nakatirik na delivery truck at mga nakaharang na traffic drum na sumasakop sa iyong linya. May paparating na sasakyan sa kabilang linya.",
            promptFil = "Paano mo ligtas na lalagpasan ang sagabal na ito?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Baradong linya na nangangailangan ng pag-iwas",
                "⚠️ Panganib 2: Kasalubong na sasakyan na may karapatan sa bukas na linya"
            ),
            optionDescriptionsFil = mapOf(
                "s06_a" to "Bilisan at piliting lumusot bago makarating ang kasalubong na sasakyan.",
                "s06_b" to "Magbagal, huminto sa likod ng sagabal sa iyong linya, magbigay-daan sa kasalubong, at lumusot lamang kapag ligtas.",
                "s06_c" to "Bumusina nang tuloy-tuloy upang piliting huminto ang kasalubong para sa iyo.",
                "s06_d" to "Umakyat sa bangketa ng mga naglalakad upang lampasan ang nakatirik na trak."
            ),
            optionExplanationsFil = mapOf(
                "s06_a" to "Ang pamimilit sumingit sa masikip na bottleneck laban sa kasalubong ay nagdudulot ng salpukan.",
                "s06_b" to "Ang sasakyang may sagabal sa linya ang dapat magbigay-daan sa trapikong nasa bukas at malinis na linya.",
                "s06_c" to "Ang pamimilit sa maling karapatan ay lumilikha ng galit sa kalsada at head-on gridlock.",
                "s06_d" to "Ang pag-akyat sa bangketa ay mahigpit na ipinagbabawal at naglalagay sa panganib sa mga tao."
            ),
            hazardIdentifiedFil = "Nakaharang na bahagi ng kalsada habang may kasalubong na may karapatan sa daan.",
            safetyPrincipleFil = "Obstruction Priority Rule — Ang linya na may sagabal ay laging nagbibigay-daan sa walang sagabal.",
            recommendedActionFil = "Maagang magbawas ng bilis, huminto na may sapat na puwang sa likod ng trak, sumilip pakaliwa, at lumusot kapag malinaw.",
            legalReferenceFil = "DPWH Kautusan Blg. 56 at Batas sa Paggawa sa Kalsada"
        ),
        7 to LocalizedScenarioData(
            titleFil = "07 — Paparating na Ambulansya o Emergency Vehicle",
            descriptionFil = "May ambulansyang mabilis na paparating mula sa likuran sa iyong linya na may umiilaw na pulang-asul na strobe lights at malalakas na sirena.",
            promptFil = "Ano ang iyong legal na obligasyon at pinakaligtas na gagawin?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mabilis na sasakyang pang-emergency na nangangailangan ng daan",
                "⚠️ Panganib 2: Biglaang pagkabig ng ibang katabing sasakyan upang magbigay-daan"
            ),
            optionDescriptionsFil = mapOf(
                "s07_a" to "Biglang huminto sa gitna mismo ng iyong kasalukuyang linya.",
                "s07_b" to "Bilisan ang takbo upang maunahan ang ambulansya hanggang makakita ng mapaglikuan.",
                "s07_c" to "Mag-signal pakanan, maayos na tumabi sa pinakakanang bangketa o shoulder, at huminto.",
                "s07_d" to "Tumutok nang mahigpit sa likod ng ambulansya upang makalusot sa mabigat na trapiko."
            ),
            optionExplanationsFil = mapOf(
                "s07_a" to "Ang paghinto sa gitna ng linya ay humaharang sa daraanan ng ambulansya sa halip na magbukas ng daan.",
                "s07_b" to "Ang pakikipagkarera sa ambulansya ay nagpapatagal sa tulong medikal at lumalabag sa batas.",
                "s07_c" to "Ayon sa R.A. 4136 Seksyon 49, obligasyon ng lahat ng driver na agad tumabi sa kanang bangketa at huminto.",
                "s07_d" to "Ang pagsunod sa loob ng 150 metro sa emergency vehicle ay labag sa batas at sanhi ng banggaan."
            ),
            hazardIdentifiedFil = "Aktibong emergency vehicle na may kagyat na pangangailangan sa right-of-way.",
            safetyPrincipleFil = "R.A. 4136 Seksyon 49 — Ganap na tungkuling tumabi sa kanan at huminto kapag may emergency vehicle.",
            recommendedActionFil = "Suriin ang kanang salamin, mag-signal pakanan, maayos na tumabi sa tabi ng kalsada, at manatiling nakahinto hanggang makalagpas ito.",
            legalReferenceFil = "R.A. 4136 Artikulo III Seksyon 49"
        ),
        8 to LocalizedScenarioData(
            titleFil = "08 — Bawal Lumusot sa Kurbada (Double Yellow Line)",
            descriptionFil = "Sumusunod ka sa isang mabagal na traysikel sa paakyat at palikong kalsada sa probinsya na may linyang solid double yellow at paparating na blind curve.",
            promptFil = "Ano ang tanging ligtas at legal na desisyon?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Kurbadang walang pananaw sa kasalubong",
                "⚠️ Panganib 2: Dobleng dilaw na linyang nagbabawal lumusot"
            ),
            optionDescriptionsFil = mapOf(
                "s08_a" to "Tumawid agad sa dobleng dilaw na linya upang mag-overtake habang mabagal ang traysikel.",
                "s08_b" to "Panatilihin ang ligtas na distansya, manatili sa sariling linya, at maghintay ng bahaging may putol-putol na linya.",
                "s08_c" to "Tumutok nang ilang pulgada sa likod ng traysikel at bumusina nang tuloy-tuloy upang mapilitan itong tumabi sa kanal.",
                "s08_d" to "Mag-overtake sa kanang gilid (unpaved dirt shoulder) sa tabi ng traysikel."
            ),
            optionExplanationsFil = mapOf(
                "s08_a" to "Ang pagtawid sa dobleng dilaw sa kurbada ay isa sa pinakanakamamatay na paglabag sa batas trapiko.",
                "s08_b" to "Ang pagpapasensya at pagsunod sa dobleng dilaw ay nagtitiyak na walang panganib ng salpukan sa kasalubong.",
                "s08_c" to "Ang pananakot sa mabagal na sasakyan ay lumilikha ng takot at sanhi ng pagbaligtad.",
                "s08_d" to "Ang paglusot sa kanang shoulder ay labag sa batas at may panganib na makabangga ng tao sa tabi."
            ),
            hazardIdentifiedFil = "Blind curve na walang paningin at solid double yellow no-passing lines.",
            safetyPrincipleFil = "Pagsunod sa Marka sa Kalsada — Ang solid double yellow line ay mahigpit na nagbabawal mag-overtake sa magkabilang direksyon.",
            recommendedActionFil = "Lumayo nang bahagya upang luminaw ang tanaw, manatili sa linya, at maghintay hanggang makarating sa tuwid na kalsadang may putol-putol na linya.",
            legalReferenceFil = "DPWH Markings Manual at R.A. 4136 Seksyon 41"
        ),
        9 to LocalizedScenarioData(
            titleFil = "09 — School Zone at Kaligtasan ng mga Bata",
            descriptionFil = "Papalapit ka sa isang pampublikong paaralan sa oras ng pagpasok ng mga mag-aaral. May dilaw na warning signs at maraming batang naglalakad sa tabi ng daan.",
            promptFil = "Paano mo dapat iangkop ang iyong pagmamaneho sa school zone na ito?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mga batang maaaring biglang tumakbo o tumawid sa kalsada",
                "⚠️ Panganib 2: Siksikang mga traysikel at van na nagbababa ng estudyante"
            ),
            optionDescriptionsFil = mapOf(
                "s09_a" to "Panatilihin ang 40 km/h at bumusina nang malakas upang lumayo ang mga bata.",
                "s09_b" to "Bawasan ang bilis sa 20 km/h o mas mababa, magmasid sa bangketa at pagitan ng mga sasakyan, at ihanda ang paa sa preno.",
                "s09_c" to "Mabilis na mag-overtake sa nakaparadang mga traysikel upang makalagpas agad sa tapat ng eskwelahan.",
                "s09_d" to "Tumitig lamang sa bumper ng kotse sa harap at huwag pansinin ang bangketa."
            ),
            optionExplanationsFil = mapOf(
                "s09_a" to "Ang malalakas na busina ay nanggugulat sa mga bata at maaaring maging sanhi ng biglaang pagtakbo sa kalsada.",
                "s09_b" to "Ayon sa R.A. 4136, ang pinakamataas na bilis sa school zone ay 20 km/h upang makahinto agad kung kinakailangan.",
                "s09_c" to "Ang pag-overtake sa tapat ng eskwelahan ay nagtatago sa paningin ng mga batang tumatawid sa harap ng nakaparadang sasakyan.",
                "s09_d" to "Ang tunnel vision ay pumipigil sa maagang pagkaalam kung may batang bumababa sa kalsada."
            ),
            hazardIdentifiedFil = "Maraming batang naglalakad at mahinang predictability sa paligid ng paaralan.",
            safetyPrincipleFil = "School Zone Speed Limits (R.A. 4136 Max 20 km/h) at Cover Braking.",
            recommendedActionFil = "Magbawas sa 20 km/h o mas mababa, ihambalang ang paa sa ibabaw ng preno (cover braking), at sumilip sa ilalim ng mga nakaparadang sasakyan.",
            legalReferenceFil = "R.A. 4136 Artikulo I Seksyon 35(b)(4)"
        ),
        10 to LocalizedScenarioData(
            titleFil = "10 — Siksikang Trapiko na may mga Motorsiklo",
            descriptionFil = "Nagmamaneho ka sa masikip na trapiko sa lungsod kung saan maraming motorsiklo ang sumisingit (lane filtering) at dumidikit sa iyong kaliwa at kanang bahagi.",
            promptFil = "Ano ang pinakamahusay na estratehiya sa maingat na pagmamaneho?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mga motorsiklong sumisingit sa masisikip na blind spot",
                "⚠️ Panganib 2: Biglaang paghinto at pag-usad sa siksikang trapiko"
            ),
            optionDescriptionsFil = mapOf(
                "s10_a" to "Gumewang-gewang sa loob ng iyong linya upang harangan ang mga motorsiklong sumisingit.",
                "s10_b" to "Panatilihin ang matatag at gitnang posisyon sa linya, iwasan ang biglaang pagkabig, at mag-signal nang maaga.",
                "s10_c" to "Bahagyang buksan ang pinto ng sasakyan upang harangin ang mga rider sa kanan.",
                "s10_d" to "Mabilis na humarurot tuwing may puwang upang maunahan ang lahat ng motorsiklo."
            ),
            optionExplanationsFil = mapOf(
                "s10_a" to "Ang sinasadyang paggewang sa linya ay nagdudulot ng matitinding pagkakasanggi at pagkasugat sa mga rider.",
                "s10_b" to "Ang pagiging maaasahan sa gitna ng linya at maagang pagsesenyas ay nagbibigay ng oras sa mga motorista na umiwas.",
                "s10_c" to "Ang pagbubukas ng pinto sa umaandar na trapiko ay isang kriminal na kapabayaan na labag sa batas.",
                "s10_d" to "Ang agresibong pagharurot sa masikip na trapiko ay nagreresulta sa sunod-sunod na banggaan."
            ),
            hazardIdentifiedFil = "Makapal na daloy ng mga motorsiklo sa magkabilang gilid ng sasakyan.",
            safetyPrincipleFil = "Disiplina sa Linya at Predictability — Manatili sa gitna at magbigay ng malinaw na hudyat sa paligid.",
            recommendedActionFil = "Panatilihing nakagitna ang sasakyan sa linya, madalas na sumilip sa salamin, iwasan ang biglaang pagkabig, at mag-signal 30m bago lumiko.",
            legalReferenceFil = "LTO Kautusan Blg. 2021-039 at R.A. 4136"
        ),
        11 to LocalizedScenarioData(
            titleFil = "11 — Pagsalubong sa Interseksyon na Walang Ilaw",
            descriptionFil = "Papalapit ka sa isang 4-way na interseksyon na walang traffic light. May sasakyang mabilis na dumarating mula sa kaliwa na hindi nagbabawas ng takbo.",
            promptFil = "Kahit ikaw ang may karapatang mauna mula sa kanan, ano ang dapat mong gawin?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Sasakyang hindi nagbibigay-daan sa interseksyong walang ilaw",
                "⚠️ Panganib 2: Panganib ng matinding T-bone collision sa gilid ng sasakyan"
            ),
            optionDescriptionsFil = mapOf(
                "s11_a" to "Bilisan ang pagpasok sa interseksyon upang igiit ang iyong legal na karapatan.",
                "s11_b" to "Magdahan-dahan, maghandang huminto, at magparaya upang maiwasan ang banggaan.",
                "s11_c" to "Pumikit, bumusina nang tuloy-tuloy, at panatilihin ang bilis ng pagtakbo.",
                "s11_d" to "Biglang kumabig sa sulok ng bangketa upang iwasan ang kabilang sasakyan."
            ),
            optionExplanationsFil = mapOf(
                "s11_a" to "Ang pagpupumilit sa karapatan laban sa sasakyang hindi hihinto ay tiyak na magbubunga ng matinding banggaan.",
                "s11_b" to "Prinsipyo sa defensive driving: 'Ang karapatan sa daan ay ibinibigay, hindi ipinagpipilitan.' Ligtas ang magparaya.",
                "s11_c" to "Ang busina ay hindi pisikal na pipigil sa kabilang sasakyan na pumasok sa iyong daraanan.",
                "s11_d" to "Ang pagkabig sa bangketa ay naglalagay sa panganib sa mga tao at maaaring magdulot ng pagbaligtad."
            ),
            hazardIdentifiedFil = "Sasakyang hindi nagpaparaya sa interseksyong walang ilaw-trapiko.",
            safetyPrincipleFil = "Defensive Priority Rule — Huwag igiit ang karapatan kung magdudulot ito ng panganib; unahin ang pag-iwas sa aksidente.",
            recommendedActionFil = "Bitiwan ang silinyador, magpreno, hayaang makatawid ang kabilang sasakyan, sumuri sa 4 na sulok, at tumawid kapag 100% ligtas.",
            legalReferenceFil = "R.A. 4136 Artikulo III Seksyon 42(a)"
        ),
        12 to LocalizedScenarioData(
            titleFil = "12 — Gabing Pagmamaneho at Nakakasilaw na Ilaw",
            descriptionFil = "Nagmamaneho ka sa madilim na pambansang lansangan sa probinsya. May paparating na trak na may nakasisilaw na headlights, habang may madilim na taong naglalakad sa iyong kanang shoulder.",
            promptFil = "Ano ang pinakaligtas na hakbang sa pagmamaneho sa gabi?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Nakasisilaw na high-beam na bumubulag sa paningin sa gabi",
                "⚠️ Panganib 2: Madilim na taong naglalakad sa gilid ng kalsada"
            ),
            optionDescriptionsFil = mapOf(
                "s12_a" to "Tumitig nang deretso sa headlights ng kasalubong upang masubaybayan ang posisyon nito.",
                "s12_b" to "Buksan din ang iyong high beam upang gumanti sa kasalubong na trak.",
                "s12_c" to "Magpalit sa low beam, magbawas ng bilis, at ituon ang tingin sa puting linya sa kanang gilid ng kalsada.",
                "s12_d" to "Patayin pansamantala ang iyong headlights upang masanay ang mata sa dilim."
            ),
            optionExplanationsFil = mapOf(
                "s12_a" to "Ang pagtitig sa maliwanag na ilaw ay nagdudulot ng 3 hanggang 7 segundong panandaliang pagkabulag.",
                "s12_b" to "Ang pagbulag din sa kasalubong ay nagpapataas ng panganib na kumabig ito nang head-on sa iyong linya.",
                "s12_c" to "Ang pagtingin sa kanang puting linya ay umiiwas sa silaw habang malinaw na nakikita ang taong naglalakad sa tabi.",
                "s12_d" to "Ang pagpatay sa ilaw sa gabi habang umaandar ay lilikha ng lubos na pagkabulag at tiyak na kamatayan."
            ),
            hazardIdentifiedFil = "Napakasilaw na ilaw kasabay ng taong naglalakad sa madilim na gilid ng daan.",
            safetyPrincipleFil = "Night Driving & Anti-Glare Protocol — Paggalang sa low beam at pagtutok sa kanang gilid ng linya.",
            recommendedActionFil = "I-low beam ang ilaw sa loob ng 150m bago ang kasalubong, bagalan ang takbo, at gabayan ang sarili gamit ang kanang linya.",
            legalReferenceFil = "R.A. 4136 Artikulo IV Seksyon 34(c)"
        ),
        13 to LocalizedScenarioData(
            titleFil = "13 — Pagmamaneho nang may Distraksyon (R.A. 10913)",
            descriptionFil = "Habang nagmamaneho nang 50 km/h sa katamtamang trapiko, biglang tumunog ang iyong cellphone sa dashboard holder na may mahalagang mensahe.",
            promptFil = "Ayon sa Batas Trapiko ng Pilipinas (R.A. 10913), ano ang dapat mong gawin?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Pagkawala ng konsentrasyon at paningin sa kalsada",
                "⚠️ Panganib 2: Biglaang pagpreno ng trapiko habang nakatingin sa screen"
            ),
            optionDescriptionsFil = mapOf(
                "s13_a" to "Mabilis na sumulyap sa ibaba at mag-text ng 1-salitang sagot gamit ang isang kamay.",
                "s13_b" to "Huwag pansinin ang cellphone habang umaandar ang sasakyan, o ligtas na tumabi sa paradahan bago ito tingnan.",
                "s13_c" to "Itaas ang cellphone sa tapat mismo ng mga mata upang sabay na makita ang screen at ang kalsada.",
                "s13_d" to "Pahawakan sa pasahero sa likod ang cellphone sa iyong balikat habang sumasagot ka."
            ),
            optionExplanationsFil = mapOf(
                "s13_a" to "Sa bilis na 50 km/h, ang pagtingin sa screen nang 3 segundo ay katumbas ng 42 metrong bulag na takbo sa daan.",
                "s13_b" to "Ang hindi paghawak sa telepono habang nagmamaneho ay nag-aalis ng distraksyon at lubos na sumusunod sa R.A. 10913.",
                "s13_c" to "Mahigpit na ipinagbabawal ng R.A. 10913 ang paglalagay ng screen sa tapat ng paningin (line of sight) ng driver.",
                "s13_d" to "Ang pag-abot ng pasahero sa tapat ng driver ay nakakasagabal sa paghawak at pagkontrol sa manibela."
            ),
            hazardIdentifiedFil = "Distraksyon sa cellphone na nagpapabagal sa reaksyon at nagtatanggal ng tingin sa kalsada.",
            safetyPrincipleFil = "R.A. 10913 (Anti-Distracted Driving Act) — Mahigpit na pagbabawal sa paggamit ng mobile devices habang nagmamaneho.",
            recommendedActionFil = "Panatilihin ang dalawang kamay sa manibela at tingin sa kalsada. Kung emergency, tumabi at pumarada muna bago sumagot.",
            legalReferenceFil = "Batas Republika Blg. 10913 (Anti-Distracted Driving Act)"
        ),
        14 to LocalizedScenarioData(
            titleFil = "14 — Antok at Pagod sa Pagmamaneho",
            descriptionFil = "Mahigit 4 na oras ka nang tuloy-tuloy na nagmamaneho sa gabi. Madalas ka nang maghikab, humahapdi ang iyong mga mata, at nagsisimulang gumewang ang kotse sa rumble strip.",
            promptFil = "Ano ang tanging mabisa at medikal na solusyon para sa labis na antok sa pagmamaneho?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Microsleep o panandaliang pagkawala ng malay sa bilis",
                "⚠️ Panganib 2: Panganib ng pagkahulog sa bangin o pagsalpok sa likod ng iba"
            ),
            optionDescriptionsFil = mapOf(
                "s14_a" to "Ibaba ang lahat ng bintana at lakasan nang husto ang radyo.",
                "s14_b" to "Uminom ng energy drink at bilisan ang takbo upang makarating agad bago makatulog.",
                "s14_c" to "Mag-signal, lumabas sa pinakamalapit na gasolinahan o rest stop, pumarada nang maayos, at umidlip nang 20-30 minuto.",
                "s14_d" to "Sampalin ang sarili paminsan-minsan at magpatuloy sa pinakamabilis na express lane."
            ),
            optionExplanationsFil = mapOf(
                "s14_a" to "Ang malamig na hangin at musika ay pansamantalang pampagising lamang; mangyayari pa rin ang microsleep sa utak.",
                "s14_b" to "Ang pagpapatakbo nang mabilis habang inaantok ay lalong nagpapalubha sa aksidente kapag nakapikit ang mata.",
                "s14_c" to "Ang pagtulog ang tanging gamot sa antok. Ang maikling power nap ay nagpapanumbalik sa bilis ng pag-iisip at reaksyon.",
                "s14_d" to "Ang paglaban sa matinding antok sa expressway ay madalas na nagreresulta sa agarang kamatayan."
            ),
            hazardIdentifiedFil = "Matinding antok at banta ng microsleep na nagdudulot ng pagkawala ng kontrol sa kotse.",
            safetyPrincipleFil = "Fatigue Management Protocol — Kilalanin ang babala ng katawan at agad na magpahinga sa ligtas na lugar.",
            recommendedActionFil = "Lumabas sa susunod na exit o service station, i-lock ang pinto, ihilig ang upuan, at umidlip nang 20-30 minuto.",
            legalReferenceFil = "R.A. 10586 at LTO Driver Fatigue Guidelines"
        ),
        15 to LocalizedScenarioData(
            titleFil = "15 — Pagkilala sa Opisyal na Karatula (STOP Sign)",
            descriptionFil = "Nasa kanang linya ka at balak mong kumanan sa pulang ilaw. Sa tabi ng ilaw-trapiko, may opisyal na karatulang nagsasabing: 'NO RIGHT TURN ON RED SIGNAL'.",
            promptFil = "Anong aksyon ang legal na ipinag-uutos ng regulasyong karatulang ito?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mga taong tumatawid habang may walk signal sa pulang ilaw",
                "⚠️ Panganib 2: Protektadong daloy ng trapiko mula sa kabilang direksyon"
            ),
            optionDescriptionsFil = mapOf(
                "s15_a" to "Kumanan pa rin kung walang kasalubong na sasakyan o traffic enforcer sa kanto.",
                "s15_b" to "Ganap na huminto bago ang stop line at manatiling nakahinto hanggang sa maging berde ang ilaw o arrow.",
                "s15_c" to "Bumusina nang dalawang beses at dahan-dahang gumulong pakanan nang hindi humihinto.",
                "s15_d" to "Buksan ang hazard emergency lights upang bigyang-katuwiran ang pagliko pakanan."
            ),
            optionExplanationsFil = mapOf(
                "s15_a" to "Ang pagbalewala sa opisyal na regulatory sign ay isang tahasang paglabag sa batas trapiko.",
                "s15_b" to "Ang regulatory signs ay mandatoryong utos. Ang paghinto ay nagpoprotekta sa mga tumatawid at sa kabilang trapiko.",
                "s15_c" to "Ang rolling stop sa pula ay nagbabalewala sa mga taong may karapatang tumawid sa pedestrian lane.",
                "s15_d" to "Ang hazard lights ay hindi nagbibigay ng exemption o pahintulot na labagin ang batas trapiko."
            ),
            hazardIdentifiedFil = "Opisyal na regulatory sign na nagbabawal kumanan habang pula ang ilaw.",
            safetyPrincipleFil = "DPWH at LTO Regulatory Traffic Sign Compliance — Ang karatulang may pulang gilid o itim na teksto ay batas.",
            recommendedActionFil = "Ganap na huminto bago ang puting stop line, panatilihing nakabukas ang turn signal, at maghintay sa berdeng ilaw.",
            legalReferenceFil = "DPWH Pamantayan at R.A. 4136 Seksyon 42"
        ),
        16 to LocalizedScenarioData(
            titleFil = "16 — Madulas na Kalsada at Pagbawi sa Dulas",
            descriptionFil = "Pumasok ka sa isang kurbada matapos ang bahagyang ambon na nagpaangat sa langis sa aspalto. Ang likurang gulong ay nagsimulang mawalan ng kapit at dumudulas palabas (oversteer).",
            promptFil = "Paano mo maibabalik ang kontrol sa manibela upang maiwasan ang pag-ikot ng kotse?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Pagkawala ng kapit ng likurang gulong na nagdudulot ng fishtailing",
                "⚠️ Panganib 2: Panganib ng ganap na pag-ikot (spin-out) sa kasalubong na linya"
            ),
            optionDescriptionsFil = mapOf(
                "s16_a" to "Mariing tapakan ang preno sagad sa sahig at biglang kabigin ang manibela sa kabilang direksyon.",
                "s16_b" to "Dahan-dahang bitiwan ang silinyador, banayad na ikabig ang manibela sa direksyon ng dulas (counter-steer), at iwasan ang biglaang pagpreno.",
                "s16_c" to "Sagad na apakan ang silinyador upang piliting humarurot lagpas sa kurbada.",
                "s16_d" to "Biglang hilahin ang emergency handbrake."
            ),
            optionExplanationsFil = mapOf(
                "s16_a" to "Ang pagpreno habang dumudulas ay nagla-lock sa 4 na gulong, nag-aalis sa manibela, at nagpapabilis sa pag-ikot.",
                "s16_b" to "Ang pagbitiw sa silinyador ay naglilipat ng timbang sa harap, habang ang banayad na counter-steer ay nagbabalik ng kapit.",
                "s16_c" to "Ang madiing pagtapak sa silinyador habang dumudulas ay lalong magpapadulas sa gulong at tiyak na iikot.",
                "s16_d" to "Ang handbrake ay magla-lock agad sa likurang gulong na magdudulot ng agarang pagbaliktad."
            ),
            hazardIdentifiedFil = "Oversteer skid sa madulas at may langis na kurbada.",
            safetyPrincipleFil = "Skid Recovery Protocol — Mag-counter-steer nang banayad sa nais na direksyon nang walang biglaang preno o silinyador.",
            recommendedActionFil = "Huwag hawakan ang preno; dahan-dahang bitiwan ang gas, ikabig nang maayos sa direksyon ng dulas, at ituwid muli kapag kumapit na.",
            legalReferenceFil = "LTO Gabay sa Maingat na Pagmamaneho at Skid Recovery"
        ),
        17 to LocalizedScenarioData(
            titleFil = "17 — Mapusok na Driver sa Likod (Tailgater)",
            descriptionFil = "May mapusok na driver ng SUV na nakatutok nang ilang pulgada sa iyong likurang bumper, nagpa-flash ng high beam, at bumubusina upang pilitin kang magpatakbo nang lagpas sa speed limit.",
            promptFil = "Ano ang pinakaligtas na paraan sa defensive driving upang palamigin ang sitwasyong ito?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Mapanirang pagtutok (tailgating) na walang puwang sa paghinto",
                "⚠️ Panganib 2: Tumitinding banta ng karahasan o road rage sa kalsada"
            ),
            optionDescriptionsFil = mapOf(
                "s17_a" to "Biglang mag-brake check upang turuan ng leksyon ang agresibong driver sa likod.",
                "s17_b" to "Panatilihin ang hinahon, mag-signal pakanan, maayos na lumipat sa mas mabagal na linya kung ligtas, at hayaan itong maunang lumagpas.",
                "s17_c" to "Pantayan ang bilis nito, ibaba ang bintana, at magpakita ng galit na senyas gamit ang kamay.",
                "s17_d" to "Sadyang harangan ang linya at bagalan ang takbo upang ipatupad ang speed limit nang mag-isa."
            ),
            optionExplanationsFil = mapOf(
                "s17_a" to "Ang brake checking ay labag sa batas, nagdudulot ng maramihang banggaan, at nagsisimula ng marahas na away sa kalsada.",
                "s17_b" to "Ang pagpaparaya ay nag-aalis sa panganib sa iyong likuran at pumipigil sa mapanganib na road rage.",
                "s17_c" to "Ang pakikipagtalo sa kalsada ay nagpapataas ng tensyon at nagiging sanhi ng aksidente dulot ng kawalan ng pokus.",
                "s17_d" to "Ang sadyang pagharang sa kalsada ay nag-uudyok sa agresibong driver na gumawa ng mas mapanganib na maniobra."
            ),
            hazardIdentifiedFil = "Agresibong tailgater at banta ng road rage sa kalsada.",
            safetyPrincipleFil = "Road Rage De-escalation — Huwag patulan; maayos na magbigay-daan upang lumayo sa panganib.",
            recommendedActionFil = "Manatiling kalmado, iwasan ang eye contact, mag-signal pakanan, lumipat nang maingat sa kanang linya, at padaanin ang nagmamadali.",
            legalReferenceFil = "R.A. 4136 Seksyon 40 at Alituntunin Laban sa Road Rage"
        ),
        18 to LocalizedScenarioData(
            titleFil = "18 — Taong Biglang Lumabas sa Harap ng Jeepney",
            descriptionFil = "Dumadaan ka sa tabi ng nakatigil na pampasaherong jeepney sa kanang linya. Biglang may lumabas na pedestrian mula sa bulag na sulok sa harap ng jeepney patungo sa iyong daraanan.",
            promptFil = "Ano ang iyong kagyat at maingat na aksyon sa loob ng isang iglap?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Nakakubling taong tumatawid mula sa bulag na sulok ng jeepney",
                "⚠️ Panganib 2: Napakaikling distansya at oras bago makapagpreno"
            ),
            optionDescriptionsFil = mapOf(
                "s18_a" to "Madiing apakan ang emergency threshold brake nang deretso sa iyong linya habang mahigpit na nakahawak sa manibela.",
                "s18_b" to "Biglang kumabig sa kasalubong na linya nang hindi nagpepreno upang makaiwas.",
                "s18_c" to "Bumusina at panatilihin ang bilis sa pag-asang babalik ang tao sa bangketa.",
                "s18_d" to "Bilisan ang takbo upang makalusot bago pa man makahakbang muli ang tao."
            ),
            optionExplanationsFil = mapOf(
                "s18_a" to "Ang madiing pagpreno nang deretso gamit ang ABS ang pinakamabilis na nagpapahinto sa sasakyan nang hindi nawawalan ng kontrol.",
                "s18_b" to "Ang biglaang pagkabig sa kabilang linya ay lumilikha ng nakamamatay na salpukang head-on sa ibang sasakyan.",
                "s18_c" to "Kadalasan ay natutulala o naninigas sa takot ang mga tao kapag binusinahan sa malapit na distansya.",
                "s18_d" to "Ang pagharurot patungo sa tumatawid na tao ay tiyak na magreresulta sa direktang pagkasagasa."
            ),
            hazardIdentifiedFil = "Taong nakatago sa likod ng pampublikong sasakyan na biglang tumawid sa kalsada.",
            safetyPrincipleFil = "Public Transport Blind Zone Protocol — Palaging asahan na may taong tatawid sa tapat o likod ng nakatigil na jeepney/bus.",
            recommendedActionFil = "Mariing apakan ang preno nang deretso habang gumagana ang ABS, hawakan nang mahigpit ang manibela, at bumusina lamang bilang babala.",
            legalReferenceFil = "LTO Alituntunin sa PUV at R.A. 4136"
        ),
        19 to LocalizedScenarioData(
            titleFil = "19 — Pumutok na Gulong sa Highway",
            descriptionFil = "Bumibiyahe ka nang 80 km/h sa expressway nang marinig mo ang malakas na pagsabog ('BANG'), nahatak nang madiin ang manibela pakaliwa, at pumutok ang kaliwang gulong sa unahan.",
            promptFil = "Ano ang tamang pamamaraan sa emergency upang mapanatili ang katatagan ng kotse?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Biglaang pagkawala ng direksyon at matinding hatak sa manibela",
                "⚠️ Panganib 2: Mataas na banta ng pagbaliktad kapag biglang nagpreno"
            ),
            optionDescriptionsFil = mapOf(
                "s19_a" to "Mariing apakan ang preno sagad sa sahig at biglang kabigin ang manibela pakanan sa shoulder.",
                "s19_b" to "Mahigpit na hawakan ang manibela gamit ang dalawang kamay sa 9 at 3, dahan-dahang bitiwan ang gas, huwag magpreno nang bigla, at gumawi sa tabi habang bumabagal.",
                "s19_c" to "Agad na ilipat ang kambiyo sa Reverse o Park upang huminto agad ang sasakyan.",
                "s19_d" to "Madiing apakan ang silinyador upang mapanatiling umiikot ang pumutok na gulong sa rim."
            ),
            optionExplanationsFil = mapOf(
                "s19_a" to "Ang biglaang pagpreno sa pumutok na gulong ay nagiging sanhi ng pagbaon ng rim sa aspalto na nagpapataob sa kotse.",
                "s19_b" to "Ang matatag na paghawak at natural na pagbagal ng makina ay pumipigil sa pagbaliktad at nagbibigay ng kontrol sa pagtabi.",
                "s19_c" to "Ang paglipat sa Park o Reverse sa 80 km/h ay sisira sa transmisyon at magla-lock sa gulong sa gitna ng expressway.",
                "s19_d" to "Ang pagharurot sa pumutok na gulong ay wawasak sa pang-ilalim ng kotse at magdudulot ng agarang pagbalentong."
            ),
            hazardIdentifiedFil = "Pumutok na gulong sa mataas na bilis na humahatak sa direksyon ng sasakyan.",
            safetyPrincipleFil = "Tire Blowout Protocol — Kontrahin ang hatak sa manibela, huwag biglang magpreno, at hayaang magbawas ng bilis ang kotse nang kusa.",
            recommendedActionFil = "Hawakan nang mahigpit ang manibela sa posisyong 9 at 3, dahan-dahang bitiwan ang silinyador, magpreno lamang kapag mabagal na, at tumabi sa shoulder.",
            legalReferenceFil = "LTO Motor Vehicle Inspection at R.A. 4136"
        ),
        20 to LocalizedScenarioData(
            titleFil = "20 — Maramihang Panganib (Compound Risk)",
            descriptionFil = "Papalapit ka sa abalang interseksyong walang ilaw sa gitna ng malakas na ulan at takip-silim. May jeepney na nagbababa sa kanan, dalawang motor na sumisingit sa kaliwa, at taong may payong na tumatawid sa unahan.",
            promptFil = "Paano mo aayusin ang pagkakasunod-sunod ng mga panganib at isasagawa ang pinakaligtas na hakbang?",
            hazardsFil = listOf(
                "⚠️ Panganib 1: Madulas na kalsada at madilim na kapaligiran sa takip-silim",
                "⚠️ Panganib 2: Tumatawid na taong nakakubli ang paningin dahil sa payong",
                "⚠️ Panganib 3: Sumisingit na mga motorsiklo sa kaliwa at nakatigil na jeep sa kanan"
            ),
            optionDescriptionsFil = mapOf(
                "s20_a" to "Bilisan ang pagtakbo sa interseksyon upang makalabas agad sa mapanganib na lugar.",
                "s20_b" to "Dahan-dahang magbagal tungo sa napakababang bilis, palawakin ang espasyo, unang magbigay-daan sa tumatawid, at bantayan ang mga motor sa salamin.",
                "s20_c" to "Bumusina nang tuloy-tuloy, mag-high beam, at piliting tumigil ang lahat para sa iyo.",
                "s20_d" to "Biglang kumabig pakaliwa sa paligid ng jeepney nang hindi tinitingnan ang kaliwang salamin para sa mga motor."
            ),
            optionExplanationsFil = mapOf(
                "s20_a" to "Ang pagmamadali sa gitna ng maraming panganib ay nagpapasimula ng maramihang salpukan at tiyak na pagkasagasa.",
                "s20_b" to "Ang pagbibigay-prayoridad sa pinakamahinang road user (pedestrian) habang nagbabagal ay nagbibigay ng sapat na oras upang maiwasan ang lahat ng panganib.",
                "s20_c" to "Ang nakasisilaw na high beam at malakas na busina ay nagdudulot ng taranta at maling galaw sa mga tao at motorista.",
                "s20_d" to "Ang biglang pagkabig nang walang pagsusuri sa salamin ay direktang magbubunga ng pagbangga sa sumisingit na motorsiklo."
            ),
            hazardIdentifiedFil = "Pinagsama-samang panganib ng ulan, dilim, tumatawid na tao, nakahimpil na jeep, at mga motorsiklo.",
            safetyPrincipleFil = "Hierarchical Risk Prioritization — Unahin ang pinakamahinang road user at magpanatili ng mabagal na takbo sa masalimuot na sitwasyon.",
            recommendedActionFil = "1. Bawasan ang bilis sa banayad na takbo. 2. Unang pagbigyan ang tumatawid. 3. Huwag kumabig sa linya ng motor. 4. Maayos na tawirin ang interseksyon.",
            legalReferenceFil = "Pambansang Pamantayan sa Maingat na Pagmamaneho at R.A. 4136"
        )
    )

    fun getLocalizedScenario(scenario: SimulationScenario, isFilipino: Boolean): SimulationScenario {
        if (!isFilipino) return scenario
        val translation = scenarioTranslations[scenario.scenarioNumber] ?: return scenario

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
