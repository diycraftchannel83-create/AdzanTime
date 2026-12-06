package com.example.ui.i18n

import com.example.domain.model.ProphetStory

data class LocalizedProphetCopy(
    val prophetName: String,
    val title: String,
    val eraOrTitle: String,
    val translation: String,
    val summaryParagraphs: List<String>,
    val keyLessons: List<String>
)

object ProphetStoriesLocalization {

    fun localize(story: ProphetStory, langTag: String): ProphetStory {
        if (langTag == "in") return story
        val copy = translations[story.id]?.get(langTag) ?: translations[story.id]?.get("en") ?: return story
        return story.copy(
            prophetName = copy.prophetName,
            title = copy.title,
            eraOrTitle = copy.eraOrTitle,
            indonesianTranslation = copy.translation,
            storyParagraphs = copy.summaryParagraphs,
            keyLessons = copy.keyLessons
        )
    }

    private val translations: Map<String, Map<String, LocalizedProphetCopy>> = mapOf(
        "ibrahim_kabah" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Ibrahim AS & Prophet Ismail AS",
                "Building the Kaaba & Prayer for Sacred Mosques",
                "Khalilullah · Father of the Prophets",
                "And [mention] when Abraham was raising the foundations of the House and [with him] Ishmael, [saying], 'Our Lord, accept [this] from us. Indeed You are the Hearing, the Knowing.'",
                listOf(
                    "By command of Allah SWT, Prophet Ibrahim AS journeyed to the barren valley of Makkah to join his son Ismail AS in raising the foundations of the Kaaba as a timeless Qibla for believers.",
                    "Even while performing this noble service, their hearts remained humble, earnestly praying that Allah would accept their worship—teaching us sincerity every time we visit a mosque."
                ),
                listOf(
                    "Enter every mosque with a sincere heart.",
                    "Ask Allah to accept our daily prayers and charity.",
                    "Make the mosque a center of unity and warmth."
                )
            ),
            "ms" to LocalizedProphetCopy(
                "Nabi Ibrahim AS & Nabi Ismail AS",
                "Membina Kaabah & Doa Memakmurkan Masjid",
                "Khalilullah · Bapa Para Nabi",
                "Dan (ingatlah) ketika Nabi Ibrahim bersama Nabi Ismail meninggikan binaan asas Baitullah sambil berdoa: 'Wahai Tuhan kami, terimalah daripada kami; sesungguhnya Engkaulah Yang Maha Mendengar lagi Maha Mengetahui.'",
                listOf(
                    "Atas perintah Allah SWT, Nabi Ibrahim AS menempuh perjalanan ke lembah Makkah bersama puteranya Nabi Ismail AS untuk membina semula asas Kaabah sebagai kiblat umat manusia.",
                    "Walaupun melakukan amal yang amat mulia, mereka tetap merendah diri dan berdoa agar ibadah mereka diterima Allah."
                ),
                listOf(
                    "Hadirkan niat ikhlas setiap kali melangkah ke masjid.",
                    "Berdoa agar setiap solat dan amal diterima Allah SWT.",
                    "Jadikan masjid pusat perpaduan umat."
                )
            ),
            "zh" to LocalizedProphetCopy(
                "易卜拉欣先知与伊斯梅尔先知",
                "建造天房与礼拜寺的祈祷",
                "安拉的挚友 · 众先知之父",
                "当时，易卜拉欣和伊斯梅尔正抬高天房的墙基，祈祷说：“我们的主啊！求你接受我们的工作，你确是全聪的，确是全知的。”",
                listOf(
                    "奉真主的命令，易卜拉欣先知与儿子伊斯梅尔在麦加山谷共同筑起克尔白的基石，为世人确立了永恒的礼拜朝向。",
                    "尽管成就伟大，他们依然怀着谦卑之心向真主祈祷，教导我们在前往清真寺时常怀虔诚与谦逊。"
                ),
                listOf(
                    "每次步入清真寺都怀抱真诚的举意。",
                    "祈求真主接纳我们的礼拜与善行。",
                    "让清真寺成为团结信众的心灵家园。"
                )
            ),
            "ja" to LocalizedProphetCopy(
                "預言者イブラーヒームとイスマーイール",
                "カアバの建設とモスクへの祈り",
                "ハリールッラー · 預言者たちの父",
                "イブラーヒームとイスマーイールが神殿の礎を築き上げた時、「主よ、私たちからお受け取りください。あなたは全聴にして全知であられます」と祈った。",
                listOf(
                    "アッラーの命を受け、預言者イブラーヒームは息子のイスマーイールと共にマッカの地でカアバの基礎を築き、永遠のキブラを定めました。",
                    "偉大な奉仕の中でも二人は謙虚さを失わず、祈りが受け入れられるよう願い続けました。"
                ),
                listOf(
                    "モスクへ向かう時は常に誠実な意図を持つこと。",
                    "日々の礼拝と善行が受け入れられるよう祈ること。",
                    "モスクを地域の絆の中心にすること。"
                )
            ),
            "ru" to LocalizedProphetCopy(
                "Пророк Ибрахим и Пророк Исмаил",
                "Возведение Каабы и молитва о принятии поклонения",
                "Халилуллах · Отец пророков",
                "Вот Ибрахим и Исмаил подняли основания Дома (Каабы): «Господь наш! Прими от нас! Воистину, Ты — Слышащий, Знающий».",
                listOf(
                    "По велению Всевышнего пророк Ибрахим вместе с сыном Исмаилом возвёл стены Каабы в Мекке, установив единую киблу для верующих.",
                    "Совершая величайший труд, они со смирением молили Аллаха принять их дело, подавая пример искренности при каждом посещении мечети."
                ),
                listOf(
                    "Входить в мечеть с искренним намерением.",
                    "Просить Аллаха о принятии молитв и благих дел.",
                    "Делать мечеть центром единства и добра."
                )
            ),
            "ko" to LocalizedProphetCopy(
                "선지자 이브라힘과 선지자 이스마일",
                "카바 건축과 성원을 위한 기도",
                "칼릴룰라 · 선지자들의 아버지",
                "이브라힘과 이스마일이 성전의 기초를 세우며 기도하였다. '주님, 저희로부터 이를 받아주소서. 진실로 주님은 모든 것을 들으시고 아시는 분이십니다.'",
                listOf(
                    "알라의 명령에 따라 선지자 이브라힘은 아들 이스마일과 함께 메카 계곡에서 카바의 기초를 다시 세워 영원한 키블라를 정립했습니다.",
                    "그 위대한 헌신 속에서도 두 선지자는 겸손하게 알라께 예배가 받아들여지기를 간구했습니다."
                ),
                listOf(
                    "모스크를 찾을 때마다 순수한 마음을 품을 것.",
                    "매일의 예배와 선행이 받아들여지길 기도할 것.",
                    "모스크를 공동체 화합의 중심으로 삼을 것."
                )
            ),
            "vi" to LocalizedProphetCopy(
                "Tiên tri Ibrahim & Tiên tri Ismail",
                "Xây dựng Kaaba & Lời cầu nguyện nơi Thánh đường",
                "Khalilullah · Cha của các Tiên tri",
                "Và khi Ibrahim cùng Ismail nâng cao nền móng Ngôi nhà (Kaaba), họ cầu nguyện: 'Lạy Thượng đế, xin chấp nhận từ chúng con; Ngài thật sự Đấng Hằng Nghe, Đấng Hằng Biết.'",
                listOf(
                    "Theo lệnh của Allah, Tiên tri Ibrahim cùng con trai Ismail đã dựng lại nền móng Kaaba tại thung lũng Makkah để làm hướng Qibla muôn đời.",
                    "Dù thực hiện công việc cao quý nhất, hai vị vẫn khiêm nhường cầu xin Allah chấp nhận lòng thành, dạy chúng ta sự chân thành mỗi khi đến thánh đường."
                ),
                listOf(
                    "Luôn giữ tâm ý chân thành mỗi khi bước vào thánh đường.",
                    "Cầu nguyện để mọi buổi lễ và việc thiện được chấp nhận.",
                    "Xây dựng thánh đường thành mái nhà đoàn kết."
                )
            ),
            "th" to LocalizedProphetCopy(
                "นบีอิบรอฮีม และ นบีอิสมาอีล",
                "การสร้างกะอ์บะฮ์และดุอาอ์เพื่อมัสยิด",
                "คอลีลุลลอฮ์ · บิดาแห่งบรรดานบี",
                "และจงรำลึกขณะที่อิบรอฮีมและอิสมาอีลยกฐานของบ้าน (กะอ์บะฮ์) ขึ้นพลางกล่าวว่า 'ข้าแต่พระเจ้าของเรา โปรดทรงรับการงานจากเราด้วยเถิด แท้จริงพระองค์เป็นผู้ทรงได้ยิน ผู้ทรงรอบรู้'",
                listOf(
                    "ตามพระบัญชาของอัลลอฮ์ ท่านนบีอิบรอฮีมและบุตรชายอิสมาอีลได้ร่วมกันสร้างฐานกะอ์บะฮ์ในมักกะฮ์ให้เป็นทิศกิบลัตของมุสลิมทั่วโลก",
                    "แม้จะทำงานอันยิ่งใหญ่ ทั้งสองยังคงนอบน้อมและขอดุอาอ์ให้พระองค์ทรงตอบรับความตั้งใจ"
                ),
                listOf(
                    "ตั้งเจตนาบริสุทธิ์ทุกครั้งที่ก้าวเข้าสู่มัสยิด",
                    "ขอดุอาอ์ให้อัลลอฮ์ทรงตอบรับการละหมาดและความดี",
                    "ทำให้มัสยิดเป็นศูนย์กลางความสามัคคีของชุมชน"
                )
            )
        ),
        "muhammad_sholat" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Muhammad ﷺ",
                "Isra Mi'raj & The Gift of Five Daily Prayers",
                "Seal of the Prophets · Mercy to the Worlds",
                "Exalted is He who took His Servant by night from al-Masjid al-Haram to al-Masjid al-Aqsa, whose surroundings We have blessed.",
                listOf(
                    "During times of deep grief, Allah honored Prophet Muhammad ﷺ with the miraculous Night Journey and Ascension from Makkah to Jerusalem and through the heavens.",
                    "Unlike other obligations, the five daily prayers were gifted directly during this ascension as an intimate sanctuary of peace for every believer."
                ),
                listOf(
                    "Guard the five daily prayers on time as spiritual gratitude.",
                    "Al-Masjid al-Haram and Al-Masjid al-Aqsa hold sacred unity.",
                    "In moments of hardship, prayer is our greatest refuge."
                )
            ),
            "ms" to LocalizedProphetCopy(
                "Nabi Muhammad ﷺ",
                "Israk Mikraj & Anugerah Solat Lima Waktu",
                "Khatamul Anbiya · Rahmatan lil 'Alamin",
                "Maha Suci Allah yang telah memperjalankan hamba-Nya pada malam hari dari Masjidil Haram ke Masjidil Aqsa yang telah Kami berkati sekelilingnya.",
                listOf(
                    "Ketika menempuh ujian dukacita, Allah memuliakan Rasulullah ﷺ dengan perjalanan malam Israk dan Mikraj menembusi tujuh petala langit.",
                    "Kefarduan solat lima waktu dikurniakan secara langsung sebagai penyejuk jiwa hamba di setiap pergantian waktu."
                ),
                listOf(
                    "Menjaga solat tepat pada waktunya sebagai tanda syukur.",
                    "Mengingati kemuliaan Masjidil Haram dan Masjidil Aqsa.",
                    "Menjadikan solat tempat mengadu saat diuji."
                )
            ),
            "zh" to LocalizedProphetCopy(
                "先知穆罕默德 ﷺ",
                "夜行登霄与五番礼拜的恩赐",
                "封印先知 · 众世界的慈悯",
                "赞美真主超绝万物，他在一夜之间使他的仆人从禁寺行到远寺，我在远寺的四周降福。",
                listOf(
                    "在经历悲痛与考验之时，真主以奇妙的夜行与登霄荣显先知穆罕默德 ﷺ。",
                    "每日五番礼拜正是在那次神圣会晤中直接赐予信众的珍贵礼物，成为心灵每日安宁的港湾。"
                ),
                listOf(
                    "按时坚守五番礼拜，表达对真主的感恩。",
                    "铭记禁寺与远寺之间的神圣纽带。",
                    "在困境中通过礼拜寻求内心的平静。"
                )
            ),
            "ja" to LocalizedProphetCopy(
                "預言者ムハンマド ﷺ",
                "イスラーとミウラージュ・五回の礼拝の授与",
                "最後の預言者 · 全世界への慈悲",
                "夜の間に、聖なるマスジド（ハラーム）から、その周囲を祝福した遠隔のマスジド（アクサー）へと、御自分のしもべを旅立たせたもうた御方こそ讃えられるべきかな。",
                listOf(
                    "深い悲しみの時期に、アッラーは預言者 ﷺ を夜の旅と天への昇天（ミウラージュ）によって栄誉づけられました。",
                    "一日五回の礼拝は、信者の心に安らぎをもたらす特別な贈り物として授けられたのです。"
                ),
                listOf(
                    "時間通りに五回の礼拝を守り感謝を表すこと。",
                    "聖なる二つのモスクの結びつきを大切にすること。",
                    "困難な時こそ礼拝に心の安らぎを求めること。"
                )
            ),
            "ru" to LocalizedProphetCopy(
                "Пророк Мухаммад ﷺ",
                "Исра и Мирадж — дар пяти ежедневных намазов",
                "Печать пророков · Милость для миров",
                "Пречист Тот, Кто перенёс Своего раба ночью из Заповедной мечети в Отдалённейшую мечеть, окрестностям которой Мы даровали благословение.",
                listOf(
                    "В период тяжёлых испытаний Аллах возвысил Пророка ﷺ чудесным ночным путешествием и вознесением на небеса.",
                    "Пять обязательных молитв были дарованы напрямую как духовная опора и утешение сердца для каждого верующего."
                ),
                listOf(
                    "Совершать пять намазов вовремя в знак благодарности.",
                    "Чтить священную связь Заповедной мечети и Аль-Аксы.",
                    "Находить покой в молитве в трудные минуты."
                )
            ),
            "ko" to LocalizedProphetCopy(
                "선지자 무함마드 ﷺ",
                "이스라와 미라즈 · 하루 다섯 번 예배의 축복",
                "최후의 선지자 · 온 세상의 자비",
                "밤중에 당신의 종을 하람 모스크에서 우리가 그 주변을 축복한 아크사 모스크로 이끄신 그분께 찬미를.",
                listOf(
                    "깊은 시련의 시기에 알라께서는 밤의 여정과 승천이라는 기적으로 선지자 ﷺ를 높이셨습니다.",
                    "하루 다섯 번의 예배는 신자의 영혼에 평안을 주는 특별한 선물로 전해졌습니다."
                ),
                listOf(
                    "제시간에 다섯 번의 예배를 지키는 감사의 마음.",
                    "메카와 예루살렘 성원의 소중한 유대를 기억하기.",
                    "어려움 속에서 예배를 통해 마음의 안식을 얻기."
                )
            ),
            "vi" to LocalizedProphetCopy(
                "Tiên tri Muhammad ﷺ",
                "Isra Mi'raj & Món quà Năm buổi lễ mỗi ngày",
                "Vị Tiên tri Cuối cùng · Lòng Thương xót cho Muôn loài",
                "Vinh quang thay Đấng đã đưa Người tôi tớ của Ngài đi trong đêm từ Thánh đường Haram đến Thánh đường Aqsa, nơi Chúng Ta đã ban phúc xung quanh.",
                listOf(
                    "Trong giai đoạn thử thách, Allah đã ban vinh dự cho Tiên tri ﷺ qua chuyến hành trình đêm kỳ diệu và lên thiên giới.",
                    "Năm buổi lễ hàng ngày được trao trực tiếp như nguồn bình an tinh thần cho mỗi tín đồ."
                ),
                listOf(
                    "Giữ gìn năm buổi lễ đúng giờ như lòng biết ơn.",
                    "Trân trọng sự gắn kết thiêng liêng giữa hai Thánh đường.",
                    "Tìm sự bình yên trong lời cầu nguyện khi gặp khó khăn."
                )
            ),
            "th" to LocalizedProphetCopy(
                "ท่านนบีมุฮัมมัด ﷺ",
                "อิสรออ์ มิอ์รอจญ์ และบัญญัติละหมาด 5 เวลา",
                "ศาสดาท่านสุดท้าย · ความเมตตาแก่สากลโลก",
                "มหาบริสุทธิ์แด่พระองค์ผู้ทรงนำบ่าวของพระองค์เดินทางในยามค่ำคืน จากมัสยิดิลฮะรอมไปยังมัสยิดิลอักศอ ซึ่งเราได้ให้ความจำเริญโดยรอบ",
                listOf(
                    "ในช่วงเวลาแห่งความเศร้า อัลลอฮ์ทรงให้เกียรติท่านนบี ﷺ ด้วยการเดินทางยามค่ำคืนและขึ้นสู่ฟากฟ้า",
                    "การละหมาด 5 เวลาถูกประทานเป็นของขวัญอันล้ำค่าเพื่อให้หัวใจของผู้ศรัทธาสงบในทุกช่วงเวลา"
                ),
                listOf(
                    "รักษาเวลาละหมาด 5 เวลาอย่างสม่ำเสมอ",
                    "ตระหนักถึงความสำคัญของมัสยิดิลฮะรอมและมัสยิดิลอักศอ",
                    "ใช้การละหมาดเป็นที่พึ่งทางใจยามพบอุปสรรค"
                )
            )
        ),
        "muhammad_hijrah" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Muhammad ﷺ",
                "The Hijrah & Birth of the Islamic Calendar",
                "1 Hijri · Cave Thawr to Madinah",
                "Do not grieve; indeed Allah is with us. And Allah sent down His tranquility upon him and supported him with forces you did not see.",
                listOf(
                    "When pursued at Cave Thawr during the migration to Madinah, Prophet Muhammad ﷺ reassured Abu Bakr with timeless trust: 'Allah is with us.'",
                    "This migration established a compassionate community centered on the mosque and later marked Year 1 of the Hijri calendar."
                ),
                listOf(
                    "The Hijri calendar inspires continuous personal growth.",
                    "Inner peace (sakinah) accompanies true reliance on Allah.",
                    "Building the mosque was the very first step in Madinah."
                )
            )
        ),
        "dawud_dzikir" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Dawud AS",
                "Glorifying Allah with Nature Morning & Evening",
                "Prophet & King · Voice of Gratitude",
                "Indeed, We subjected the mountains [to praise] with him, exalting [Allah] in the evening and at sunrise.",
                listOf(
                    "Prophet Dawud AS was renowned for steady daily worship—night prayers, fasting, and constant remembrance at dawn and dusk.",
                    "The Quran recounts that even mountains and birds joined his morning and evening glorification."
                ),
                listOf(
                    "Morning/evening dhikr and Dhuha prayer align the heart with creation.",
                    "Consistent daily worship is more beloved than rare bursts.",
                    "Use your voice and blessings to praise Allah."
                )
            )
        ),
        "yunus_doa" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Yunus AS",
                "Dhikr in the Depths of Night & Sea",
                "Dhun-Nun · Power of Sincere Repentance",
                "And he called out within the darknesses, 'There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.'",
                listOf(
                    "Inside three layers of darkness—night, ocean depths, and the great fish—Prophet Yunus AS never lost hope and turned to Allah in tasbih.",
                    "Allah answered his call and rescued him, making this dua a beacon for nightly reflection and Tahajud."
                ),
                listOf(
                    "No hardship is too dark for the light of dhikr.",
                    "Humility and praise open the doors of relief.",
                    "Recite the dua of Yunus AS during evening reflection."
                )
            )
        ),
        "musa_asyura" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Musa AS",
                "Parting the Red Sea & Gratitude of Ashura",
                "Kalimullah · Deliverer of Bani Israel",
                "[Moses] said, 'No! Indeed, with me is my Lord; He will guide me.' Then We inspired to Moses, 'Strike with your staff the sea.'",
                listOf(
                    "Facing Pharaoh's army behind and the sea ahead, Prophet Musa AS declared unwavering faith, and Allah parted the waters.",
                    "Observed on 10 Muharram (Ashura), this victory inspired the sunnah fast of gratitude."
                ),
                listOf(
                    "Fasting on Ashura expresses gratitude for divine help.",
                    "Certainty in Allah brings courage in impossible moments.",
                    "Guidance comes through steadfast obedience."
                )
            )
        ),
        "ibrahim_qurban" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Ibrahim AS",
                "Supreme Devotion & Lesson of Eid al-Adha",
                "Exemplar of Submission · Month of Dhul-Hijjah",
                "O my father, do as you are commanded. You will find me, if Allah wills, of the steadfast.",
                listOf(
                    "Tested with the command to sacrifice his beloved son Ismail, Prophet Ibrahim AS and Ismail responded with gentle patience and complete trust.",
                    "Allah ransomed Ismail with a great sacrifice, commemorated every 10 Dhul-Hijjah as Eid al-Adha."
                ),
                listOf(
                    "Love for Allah transcends worldly attachments.",
                    "Gentle faith-filled parenting nurtures steadfast children.",
                    "Sharing Qurbani spreads compassion in the community."
                )
            )
        ),
        "sulaiman_syukur" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Sulaiman AS",
                "Gratitude Amid Busy Leadership",
                "Prophet & Wise King",
                "My Lord, enable me to be grateful for Your favor which You have bestowed upon me and upon my parents and to do righteousness of which You approve.",
                listOf(
                    "Gifted with an unmatched kingdom and understanding of birds and ants, Prophet Sulaiman AS smiled gently and turned immediately to gratitude rather than pride.",
                    "His prayer reminds us to pause amidst busy midday work for Dhuhr and Asr with humble thankfulness."
                ),
                listOf(
                    "Pausing work for Dhuhr & Asr shows gratitude for sustenance.",
                    "True greatness is gentle toward the smallest creatures.",
                    "Practice the gratitude dua of Surah An-Naml 27:19 daily."
                )
            )
        ),
        "yusuf_sabar" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Yusuf AS",
                "Patience, Integrity & Light of Daily Quran",
                "As-Siddiq · The Best of Stories",
                "Indeed, he who fears Allah and is patient, then indeed, Allah does not allow to be lost the reward of those who do good.",
                listOf(
                    "From a dark well to wrongful imprisonment, Prophet Yusuf AS preserved dignity, faith, and beautiful patience.",
                    "Allah elevated him with wisdom and reunited his family—an uplifting story for daily Quran reflection."
                ),
                listOf(
                    "Piety and patience always lead to unexpected honor.",
                    "Daily Quran reading strengthens spiritual resilience.",
                    "Forgiveness when in power is the hallmark of prophets."
                )
            )
        ),
        "nuh_ikhtiar" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Nuh AS",
                "Steadfast Effort & Beginning Every Journey with Bismillah",
                "Ulul Azmi · First Messenger",
                "And [Noah] said, 'Embark therein; in the name of Allah is its course and its anchorage. Indeed, my Lord is Forgiving and Merciful.'",
                listOf(
                    "For centuries Prophet Nuh AS persevered in calling people to truth and diligently built the ark far from the sea.",
                    "As the voyage began, he taught believers to begin every trip and step toward a mosque with Bismillah."
                ),
                listOf(
                    "Begin every journey to the mosque with Bismillah.",
                    "Stay consistent in goodness even when unsupported.",
                    "Pair hard work with trust in Allah's mercy."
                )
            )
        ),
        "adam_taubat" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Adam AS",
                "The First Prayer of Repentance & Nightly Reflection",
                "Father of Humanity · First Prophet",
                "Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy upon us, we will surely be among the losers.",
                listOf(
                    "When Prophet Adam AS slipped, he made no excuses—instead, he immediately turned back to Allah with sincere humility.",
                    "This verse inspires nightly self-reflection (muhasabah) before rest."
                ),
                listOf(
                    "Honest repentance is a noble human strength.",
                    "Recite Surah Al-A'raf 7:23 during nightly reflection.",
                    "Allah's mercy is always greater than our mistakes."
                )
            )
        ),
        "isa_berkah" to mapOf(
            "en" to LocalizedProphetCopy(
                "Prophet Isa AS",
                "Blessings Wherever You Are Through Prayer & Charity",
                "Al-Masih · Son of Maryam",
                "And He has made me blessed wherever I am and has enjoined upon me prayer and zakah as long as I remain alive.",
                listOf(
                    "Speaking miraculously in the cradle to defend his mother Maryam, Prophet Isa AS declared that prayer and charity anchor a blessed life anywhere.",
                    "Wherever we travel or reside, keeping our prayers and generosity brings lasting barakah."
                ),
                listOf(
                    "Consistent prayer brings blessings wherever you travel.",
                    "Balance worship with social care and charity.",
                    "Honor and care for your parents."
                )
            )
        )
    )
}
