const misafirSekmeleri = [...document.querySelectorAll("[data-bolum]")];
let arananTarihler = null;
let aramaSirasi = 0;

function aralik(giris, cikis) {
    return new URLSearchParams({giris, cikis}).toString();
}

async function odaTipleriniDoldur() {
    const tipler = await api("/oda-tipleri");
    $("oda-tipleri").innerHTML = '<option value="">Tüm oda tipleri</option>' +
        tipler.map(t => '<option value="' + guvenli(t.odaTipiId) + '">' + guvenli(t.tipAdi) + '</option>').join("");
}

async function odaAra(e) {
    e?.preventDefault();
    const giris = $("giris-tarih").value;
    const cikis = $("cikis-tarih").value;
    if (giris < gunDegeri() || cikis <= giris) {
        bildirim("Giriş ve çıkış tarihlerini kontrol edin.", true);
        return;
    }
    const sira = ++aramaSirasi;
    arananTarihler = {giris, cikis};
    let sorgu = aralik(giris, cikis);
    if ($("oda-tipleri").value) sorgu += "&odaTipiId=" + encodeURIComponent($("oda-tipleri").value);
    $("oda-sonuclari").innerHTML = bos("Odalar aranıyor...");
    $("arama-tarih").textContent = tarih(giris) + " – " + tarih(cikis);
    $("arama-baslik").textContent = "Müsait odalar";
    try {
        const odalar = await api("/odalar/musait?" + sorgu);
        const fiyatlar = await Promise.all(odalar.map(oda =>
            api("/odalar/" + oda.odaId + "/fiyat?" + aralik(giris, cikis)).catch(() => null)));
        if (sira !== aramaSirasi) return;
        $("arama-baslik").textContent = "Müsait odalar (" + odalar.length + ")";
        $("oda-sonuclari").innerHTML = odalar.length ? '<div class="room-grid">' + odalar.map((oda, i) => {
            const fiyat = fiyatlar[i];
            return '<article class="room-card"><div class="room-top"><span class="room-number">Oda ' +
                guvenli(oda.odaNumarasi) + '</span><span class="badge bos">Müsait</span></div><h3>' +
                guvenli(oda.tipAdi) + '</h3><div class="room-details"><span>' + guvenli(oda.kapasite) +
                ' kişilik</span><span>Kat ' + guvenli(oda.kat ?? "—") + '</span></div><div class="room-price"><div>' +
                (fiyat ? '<strong>' + guvenli(para(fiyat.toplam)) + '</strong><small>' + guvenli(fiyat.geceSayisi) + ' gece toplam</small>' :
                    '<small>Bu tarihler için fiyat tanımlanmamış.</small>') + '</div>' +
                (fiyat ? islemButonu("Rezervasyon yap", "rezervasyon", oda.odaId, "") : "") + '</div></article>';
        }).join("") + '</div>' : bos("Bu tarihlerde uygun oda bulunamadı. Farklı tarihler seçebilirsiniz.");
    } catch (hata) {
        if (sira === aramaSirasi) {
            $("oda-sonuclari").innerHTML = bos("Odalar getirilemedi.");
            bildirim(hata.message, true);
        }
    }
}

async function rezervasyonYap(id) {
    if (!arananTarihler) return;
    const tarihler = {...arananTarihler};
    const fiyat = await api("/odalar/" + id + "/fiyat?" + aralik(tarihler.giris, tarihler.cikis));
    if (!confirm(tarih(tarihler.giris) + " – " + tarih(tarihler.cikis) + "\nToplam: " +
            para(fiyat.toplam) + "\nRezervasyon talebi oluşturulsun mu?")) return;
    const sonuc = await api("/rezervasyonlar/benim", "POST", {
        odaId: id, girisTarihi:tarihler.giris, cikisTarihi:tarihler.cikis
    });
    await bolumGoster("rezervasyonlar");
    bildirim("Rezervasyon talebiniz oluşturuldu. Rezervasyon numarası: " + sonuc.rezervasyonId + ". Onay bekleniyor.");
}

async function rezervasyonlariGetir() {
    $("rezervasyon-listesi").innerHTML = bos("Kayıtlar yükleniyor...");
    try {
        const [rez, odalar] = await Promise.all([api("/rezervasyonlar/benim"), api("/odalar")]);
        const odaMap = new Map(odalar.map(o => [o.odaId,o.odaNumarasi]));
        $("rezervasyon-listesi").innerHTML = tablo(["Rez. no", "Oda", "Giriş", "Çıkış", "Durum", "İşlemler"],
            rez.map(r => [guvenli(r.rezervasyonId),guvenli(odaMap.get(r.odaId) || r.odaId),
                guvenli(tarih(r.girisTarihi)),guvenli(tarih(r.cikisTarihi)),rozet(r.durum),
                islemButonu("Tutar", "tutar", r.rezervasyonId) +
                (["beklemede","onaylandi"].includes(r.durum) ? islemButonu("İptal et","iptal",r.rezervasyonId,"danger") : "")]));
    } catch (hata) {
        $("rezervasyon-listesi").innerHTML = bos("Kayıtlar getirilemedi.");
        bildirim(hata.message, true);
    }
}

async function gecmisKonaklamalariGetir() {
    $("gecmis-listesi").innerHTML = bos("Konaklamalar yükleniyor...");
    try {
        const konaklamalar = await api("/konaklamalar/benim");
        $("gecmis-listesi").innerHTML = konaklamalar.length ?
            tablo(["Rez. no", "Oda", "Gerçek giriş", "Gerçek çıkış", "Durum", "İşlemler"],
                konaklamalar.map(k => [guvenli(k.rezervasyonId), guvenli(k.odaNumarasi),
                    guvenli(tarih(k.gercekGiris)), guvenli(tarih(k.gercekCikis)),
                    rozet(k.durum), islemButonu("Tutar", "tutar", k.rezervasyonId)])) :
            bos("Henüz tamamlanmış konaklamanız yok.");
    } catch (hata) {
        $("gecmis-listesi").innerHTML = bos("Konaklamalar getirilemedi.");
        bildirim(hata.message, true);
    }
}

async function hizmetleriGetir() {
    $("hizmet-listesi").innerHTML = bos("Hizmetler yükleniyor...");
    try {
        const hizmetler = (await api("/ek-hizmetler")).filter(h => h.durum === "aktif");
        $("hizmet-listesi").innerHTML = hizmetler.length ? hizmetler.map(h =>
            '<article class="room-card"><h3>' + guvenli(h.hizmetAdi) + '</h3>' +
            (h.aciklama ? '<p class="muted">' + guvenli(h.aciklama) + '</p>' : '') +
            '<div class="room-price"><strong>' + guvenli(para(h.ucret)) + '</strong><small>Birim ücret</small></div></article>').join("") :
            bos("Şu anda sunulan ek hizmet yok.");
    } catch (hata) { bildirim(hata.message,true); }
}

async function bolumGoster(ad) {
    bolumSec(misafirSekmeleri, ad);
    for (const bolum of ["arama","rezervasyonlar","gecmis","hizmetler"]) $(bolum + "-bolum").hidden = ad !== bolum;
    bildirim("");
    if (ad === "rezervasyonlar") await rezervasyonlariGetir();
    if (ad === "gecmis") await gecmisKonaklamalariGetir();
    if (ad === "hizmetler") await hizmetleriGetir();
    if (ad === "arama") await odaAra();
}

async function misafirIslemi(e) {
    const b = e.target.closest("[data-islem]");
    if (!b || b.disabled) return;
    const id = Number(b.dataset.id);
    b.disabled = true;
    try {
        if (b.dataset.islem === "rezervasyon") await rezervasyonYap(id);
        if (b.dataset.islem === "iptal" && confirm("Rezervasyon iptal edilsin mi?")) {
            await api("/rezervasyonlar/benim/" + id + "/iptal", "PUT");
            await rezervasyonlariGetir();
            bildirim("Rezervasyon iptal edildi.");
        }
        if (b.dataset.islem === "tutar") {
            const tutar = await api("/rezervasyonlar/benim/" + id + "/tutar");
            bilgiAc("Rezervasyon #" + id, [["Toplam",para(tutar.toplam)],["Ödenen",para(tutar.odenen)],["Kalan",para(tutar.kalan)]]);
        }
    } catch (hata) { bildirim(hata.message,true); }
    finally { b.disabled = false; }
}

if (yetkiKontrol(["MISAFIR"])) {
    $("giris-tarih").min = gunDegeri();
    $("giris-tarih").value = gunDegeri();
    $("cikis-tarih").value = gunDegeri(1);
    $("cikis-tarih").min = gunDegeri(1);
    $("giris-tarih").onchange = () => {
        const sonraki = new Date($("giris-tarih").value + "T12:00:00");
        sonraki.setDate(sonraki.getDate()+1);
        const min = sonraki.getFullYear() + "-" + String(sonraki.getMonth()+1).padStart(2,"0") + "-" + String(sonraki.getDate()).padStart(2,"0");
        $("cikis-tarih").min = min;
        if ($("cikis-tarih").value < min) $("cikis-tarih").value = min;
    };
    $("arama-form").onsubmit = odaAra;
    $("rez-yenile").onclick = rezervasyonlariGetir;
    $("gecmis-yenile").onclick = gecmisKonaklamalariGetir;
    misafirSekmeleri.forEach(b => b.onclick = () => bolumGoster(b.dataset.bolum));
    document.addEventListener("click", misafirIslemi);
    odaTipleriniDoldur().catch(h => bildirim(h.message,true));
    odaAra();
}
