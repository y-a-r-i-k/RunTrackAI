package com.runtrack.app.i18n

import com.runtrack.domain.community.ReportReason

internal object TurkishCommunityStrings : CommunityStrings {
    override val title = "Topluluk"
    override val rulesTitle = "Kurallar"
    override val rules = listOf(
        "Başkalarına saygılı ol: hakaret ve tehdit yok.",
        "Reklam ve spam yok.",
        "Başkalarının kişisel bilgilerini ve ev adresini paylaşma.",
        "Diğer koşucuların tavsiyeleri doktorun yerini tutmaz.",
    )
    override val nickname = "Takma ad"
    override fun nicknameHint(min: Int, max: Int) =
        "Bunu başkaları görür, e-postanı kimse görmez. $min ile $max arası harf, rakam ve _"
    override val acceptRules = "Kuralları kabul et ve katıl"
    override val noTopics = "Henüz konu yok. İlkini sen aç!"
    override val newTopic = "Yeni konu"
    override val topicTitle = "Başlık"
    override val topicText = "Metin"
    override val publish = "Yayınla"
    override val showMore = "Daha fazla göster"
    override fun commentCount(count: Int) = "Yorumlar: $count"
    override val noComments = "Henüz yorum yok."
    override val showEarlier = "Öncekileri göster"
    override val yourComment = "Yorumun"
    override val send = "Gönder"
    override val deleteTopicQuestion = "Konu tüm yorumlarıyla silinsin mi?"
    override val deleteCommentQuestion = "Yorum silinsin mi?"
    override val cannotBeRestored = "Bu işlem geri alınamaz."
    override val city = "Şehir"
    override val allCities = "Tüm şehirler"
    override val otherCity = "Başka şehir"
    override val noCity = "Şehirsiz"
    override val findCity = "Şehir bul"
    override val cityHint = "Adını yazmaya başlayın"
    override val yourCity = "Şehriniz"
    override val yourCityHint = "Seçimde ilk sırada çıkar. Başkaları görmez."
    override val noTopicsInCity = "Bu şehirde henüz konu yok. İlkini siz açın!"
    override val actions = "İşlemler"
    override val report = "Şikâyet et"
    override val reported = "Şikâyet edildi"
    override val reportQuestion = "Sorun nedir?"
    override fun reason(reason: ReportReason) = when (reason) {
        ReportReason.SPAM -> "Spam veya reklam"
        ReportReason.INSULT -> "Hakaret"
        ReportReason.DANGER -> "Tehlikeli tavsiye veya tehdit"
        ReportReason.OTHER -> "Başka bir şey"
    }
    override val block = "Koşucuyu gizle"
    override fun blockQuestion(nickname: String) = "$nickname gizlensin mi?"
    override val blockHint =
        "Bu koşucunun konularını ve yorumlarını artık görmezsin. Bundan haberi olmaz. Profilinden geri alabilirsin."
    override val profile = "Profil"
    override val blockedRunners = "Gizlenen koşucular"
    override val nobodyBlocked = "Kimseyi gizlemedin."
    override val unblock = "Göster"
    override val moderation = "Moderasyon"
    override val noReports = "Yeni şikâyet yok."
    override val hide = "Herkesten gizle"
    override val hideQuestion = "Herkesten gizlensin mi?"
    override val dismiss = "Kalsın"
    override val ban = "Yazmasını yasakla"
    override fun banQuestion(nickname: String) = "$nickname için yazma yasaklansın mı?"
    override val banHint = "Koşucu yalnızca okuyabilir. Yasağı bu ekranda kaldırabilirsin."
    override val bannedRunners = "Yazması yasak olanlar"
    override val unban = "İzin ver"
    override fun invalidNickname(min: Int, max: Int) =
        "Takma ad: $min ile $max arası harf, rakam ve _, Latin ve Kiril harfleri karışık olamaz"
    override val nicknameTaken = "Bu takma ad alınmış"
    override val nicknameNeeded = "Önce bir takma ad seç"
    override val writingBanned = "Bir moderatör yazmanı yasakladı"
    override val postNotFound = "Bu konu veya yorum artık yok"
    override val runnerNotFound = "Böyle bir koşucu yok"
    override val moderatorOnly = "Bunu yalnızca moderatör yapabilir"
    override val topicIncomplete = "Başlığı ve metni doldur"
    override val cityNotFound = "Bu şehir listede yok"
}
