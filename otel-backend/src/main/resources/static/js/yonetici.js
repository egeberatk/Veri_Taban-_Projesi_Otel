const yonetimSekmeleri = [...document.querySelectorAll("[data-bolum]")];
const icerik = $("yonetim-icerik");
let aktifYonetimBolumu = "raporlar";
let kayitlar = [];
let odaTipleri = [];
let yuklemeSirasi = 0;
const rolSecenekleri = [["MISAFIR","Misafir"],["RESEPSIYON","Resepsiyon"],["YONETICI","Yönetici"]];
const tipAdi = id => odaTipleri.find(t => t.odaTipiId === id)?.tipAdi || "Oda tipi #" + id;
const metin = (ad, etiket, maxlength, gerekli = true) => ({ad,etiket,maxlength,gerekli});
const sayi = (ad, etiket, min = 1, step = 1, gerekli = true) => ({ad,etiket,tip:"number",min,step,gerekli});
const gun = (ad, etiket) => ({ad,etiket,tip:"date"});
const secim = (ad, etiket, secenekler, sayisal = false) => ({ad,etiket,tip:"select",secenekler,sayisal});
const aciklama = {ad:"aciklama",etiket:"Açıklama",tip:"textarea",maxlength:255,gerekli:false};
const yonetim = {
    "odalar": {
        baslik:"Odalar", aciklama:"Otelin oda numaralarını, oda tiplerini ve katlarını yönetin.", id:"odaId",
        alanlar:() => [metin("odaNumarasi","Oda numarası",10),secim("odaTipiId","Oda tipi",secenekler(odaTipleri,"odaTipiId",t=>t.tipAdi),true),sayi("kat","Kat",-20,1,false)],
        sutunlar:["Oda no","Oda tipi","Kat","Durum"],
        satir:o => [guvenli(o.odaNumarasi),guvenli(tipAdi(o.odaTipiId)),guvenli(o.kat ?? "—"),rozet(o.durum)]
    },
    "oda-tipleri": {
        baslik:"Oda tipleri", aciklama:"Oda tiplerini ve misafir kapasitesini düzenleyin.", id:"odaTipiId",
        alanlar:() => [metin("tipAdi","Tip adı",50),sayi("kapasite","Kapasite"),aciklama],
        sutunlar:["Tip adı","Kapasite","Açıklama"],
        satir:t => [guvenli(t.tipAdi),guvenli(t.kapasite),guvenli(t.aciklama || "—")]
    },
    "sezon-fiyatlari": {
        baslik:"Sezon fiyatları", aciklama:"Oda tiplerine ve tarih aralıklarına göre gecelik fiyat tanımlayın.", id:"sezonFiyatiId",
        alanlar:() => [secim("odaTipiId","Oda tipi",secenekler(odaTipleri,"odaTipiId",t=>t.tipAdi),true),metin("sezonAdi","Sezon adı",50),gun("baslangicTarihi","Başlangıç"),gun("bitisTarihi","Bitiş"),sayi("gecelikFiyat","Gecelik fiyat (TL)",0.01,0.01)],
        sutunlar:["Sezon","Oda tipi","Başlangıç","Bitiş","Gecelik fiyat"],
        satir:s => [guvenli(s.sezonAdi),guvenli(tipAdi(s.odaTipiId)),guvenli(tarih(s.baslangicTarihi)),guvenli(tarih(s.bitisTarihi)),guvenli(para(s.gecelikFiyat))]
    },
    "ek-hizmetler": {
        baslik:"Ek hizmetler", aciklama:"Otelin ek hizmetlerini ve birim ücretlerini yönetin.", id:"hizmetId",
        alanlar:() => [metin("hizmetAdi","Hizmet adı",100),sayi("ucret","Ücret (TL)",0,0.01),secim("durum","Durum",[["aktif","Aktif"],["pasif","Pasif"]]),aciklama],
        sutunlar:["Hizmet","Ücret","Durum","Açıklama"],
        satir:h => [guvenli(h.hizmetAdi),guvenli(para(h.ucret)),rozet(h.durum),guvenli(h.aciklama || "—")]
    },
    "personeller": {
        baslik:"Personel", aciklama:"Personelin görev ve çalışma durumlarını yönetin.", id:"personelId",
        alanlar:() => [metin("ad","Ad",45),metin("soyad","Soyad",45),metin("telefon","Telefon",20,false),metin("gorev","Görev",50),gun("iseBaslamaTarihi","İşe başlama tarihi"),{ad:"aktifMi",etiket:"Aktif personel",tip:"checkbox",deger:true}],
        sutunlar:["Ad soyad","Görev","Telefon","İşe başlama","Durum"],
        satir:p => [guvenli(p.ad+" "+p.soyad),guvenli(p.gorev),guvenli(p.telefon||"—"),guvenli(tarih(p.iseBaslamaTarihi)),rozet(p.aktifMi?"aktif":"pasif")]
    },
    "kullanicilar": {
        baslik:"Kullanıcı yetkileri", aciklama:"Kayıtlı hesapların rollerini ve aktiflik durumunu düzenleyin.", id:"kullaniciId", saltYetki:true,
        alanlar:() => [secim("rol","Rol",rolSecenekleri),{ad:"aktifMi",etiket:"Aktif hesap",tip:"checkbox"}],
        sutunlar:["ID","E-posta","Rol","Durum"],
        satir:k => [guvenli(k.kullaniciId),guvenli(k.email),guvenli(durumAdi(k.rol)),rozet(k.aktifMi?"aktif":"pasif")]
    },
    "islem-loglari": {
        baslik:"İşlem kayıtları", aciklama:"Veritabanı tetikleyicilerinin tuttuğu kayıtları görüntüleyin.", id:"logId", sadeceOku:true,
        sutunlar:["Kayıt","Tablo","İşlem","Kayıt ID","Kullanıcı ID","Tarih"],
        satir:l => [guvenli(l.logId),guvenli(l.tabloAdi),guvenli(durumAdi(l.islemTipi)),guvenli(l.kayitId),guvenli(l.kullaniciId ?? "—"),guvenli(tarih(l.islemTarihi))]
    }
};

function yonetimTablosu() {
    const k = yonetim[aktifYonetimBolumu];
    if (!k || !$("yonetim-tablo")) return;
    const sorgu = $("kayit-ara").value.toLocaleLowerCase("tr-TR");
    const filtre = kayitlar.filter(r => Object.values(r).join(" ").toLocaleLowerCase("tr-TR").includes(sorgu) ||
            k.satir(r).join(" ").toLocaleLowerCase("tr-TR").includes(sorgu));
    const sirali = [...filtre].sort((a,b) => b[k.id] - a[k.id]);
    $("yonetim-tablo").innerHTML = tablo([...k.sutunlar,...(k.sadeceOku ? [] : ["İşlemler"])], sirali.map(r =>
        [...k.satir(r),...(k.sadeceOku ? [] : [islemButonu(k.saltYetki?"Yetki düzenle":"Düzenle","duzenle",r[k.id]) +
            (k.saltYetki ? "" : islemButonu("Sil","sil",r[k.id],"danger"))])]));
    $("kayit-adet").textContent = filtre.length + " / " + kayitlar.length + " kayıt";
}

async function yonetimKayitlariniGetir() {
    const ad = aktifYonetimBolumu;
    const sira = ++yuklemeSirasi;
    $("yonetim-tablo").innerHTML = bos("Kayıtlar yükleniyor...");
    const sonuc = await api("/" + ad);
    if (ad !== aktifYonetimBolumu || sira !== yuklemeSirasi) return;
    kayitlar = sonuc;
    yonetimTablosu();
}

async function yonetimBolumGoster(ad) {
    aktifYonetimBolumu = ad;
    ++yuklemeSirasi;
    bolumSec(yonetimSekmeleri, ad);
    bildirim("");
    if (ad === "raporlar") {
        $("sayfa-baslik").textContent = "Aylık rapor";
        $("sayfa-aciklama").textContent = "Otelin doluluk ve gelir bilgileri.";
        await raporEkrani();
        return;
    }
    const k = yonetim[ad];
    $("sayfa-baslik").textContent = k.baslik;
    $("sayfa-aciklama").textContent = k.aciklama;
    icerik.innerHTML = '<div class="card"><div class="section-head"><h2>' + guvenli(k.baslik) + '</h2>' +
        (!k.saltYetki && !k.sadeceOku ? '<button data-islem="ekle">Yeni kayıt</button>' : '') + '</div>' +
        '<div class="toolbar"><input id="kayit-ara" type="search" aria-label="Kayıtlarda ara" placeholder="Kayıtlarda ara...">' +
        '<button class="secondary" data-islem="yenile">Yenile</button></div><div id="yonetim-tablo"></div><p class="table-info" id="kayit-adet"></p></div>';
    $("kayit-ara").oninput = yonetimTablosu;
    kayitlar = [];
    try {
        if (["odalar","sezon-fiyatlari"].includes(ad)) odaTipleri = await api("/oda-tipleri");
        if (aktifYonetimBolumu === ad) await yonetimKayitlariniGetir();
    } catch (hata) {
        if (aktifYonetimBolumu === ad) {
            $("yonetim-tablo").innerHTML = bos("Kayıtlar yüklenemedi.");
            bildirim(hata.message,true);
        }
    }
}

async function raporEkrani() {
    const simdi = new Date();
    icerik.innerHTML = '<div class="card"><div class="section-head"><h2>Dönem seçimi</h2></div><form id="rapor-form" class="inline-form">' +
        '<label>Yıl<input name="yil" type="number" min="1000" max="9998" value="' + simdi.getFullYear() + '" required></label>' +
        '<label>Ay<select name="ay">' + Array.from({length:12},(_,i) => '<option value="' + (i+1) + '"' +
        (i===simdi.getMonth()?' selected':'')+'>'+ new Date(2000,i,1).toLocaleDateString("tr-TR",{month:"long"})+'</option>').join("") +
        '</select></label><button type="submit">Raporu getir</button></form><div id="rapor-sonuc"></div></div>' +
        '<div class="card"><div class="section-head"><h2>Güncel oda durumları</h2></div><div id="rapor-odalar"></div></div>';
    $("rapor-form").onsubmit = raporGetir;
    await Promise.all([raporGetir(),odaDurumRaporu()]);
}

async function raporGetir(e) {
    e?.preventDefault();
    const form = $("rapor-form");
    const sonucAlani = $("rapor-sonuc");
    if (!form || !sonucAlani) return;
    sonucAlani.innerHTML = bos("Rapor hazırlanıyor...");
    try {
        const r = await api("/raporlar/aylik?" + new URLSearchParams(new FormData(form)));
        if (!sonucAlani.isConnected) return;
        sonucAlani.innerHTML = '<div class="metrics">' + metrik("Toplam gelir",para(r.gelir)) +
            metrik("Doluluk oranı","%"+Number(r.dolulukOrani).toLocaleString("tr-TR",{maximumFractionDigits:2})) +
            metrik("Rezerve oda-gece",r.rezerveGece) + metrik("Toplam oda-gece",r.toplamOdaGece) +
            '</div><div class="section-head"><h3>Rezerve edilen kapasite</h3><span class="muted">' +
            guvenli(r.rezerveGece) + " / " + guvenli(r.toplamOdaGece) + '</span></div><div class="progress-bar" role="progressbar" aria-label="Doluluk" aria-valuenow="' +
            Math.min(100,Math.max(0,Number(r.dolulukOrani))) + '" aria-valuemin="0" aria-valuemax="100"><span style="width:' +
            Math.min(100,Math.max(0,Number(r.dolulukOrani))) + '%"></span></div>';
    } catch (hata) {
        if (sonucAlani.isConnected) { sonucAlani.innerHTML=bos("Rapor getirilemedi."); bildirim(hata.message,true); }
    }
}

async function odaDurumRaporu() {
    const alan=$("rapor-odalar");
    try {
        const odalar=await api("/raporlar/oda-durumlari");
        if (!alan.isConnected) return;
        alan.innerHTML = '<div class="metrics">' + ["bos","dolu","temizlikte","bakimda"].map(d =>
            metrik(durumAdi(d),odalar.filter(o=>o.durum===d).length)).join("") + '</div>' +
            tablo(["Oda","Durum","Son temizlik"],odalar.map(o=>[guvenli(o.odaNumarasi),rozet(o.durum),guvenli(tarih(o.sonTemizlikTarihi))]));
    } catch (hata) { if (alan.isConnected) { alan.innerHTML=bos("Oda durumları getirilemedi."); bildirim(hata.message,true); } }
}

function yonetimFormu(id) {
    const ad = aktifYonetimBolumu;
    const k = yonetim[ad];
    const r = id ? kayitlar.find(x => x[k.id] === id) : null;
    if (id && !r) return;
    const alanlar = k.alanlar().map(a => ({...a,deger:r ? r[a.ad] : (a.deger ?? "")}));
    formAc(k.saltYetki ? "Kullanıcı yetkisi" : id ? "Kaydı düzenle" : "Yeni kayıt", alanlar, async veri => {
        let yol="/" + ad + (id ? "/" + id : "");
        if (k.saltYetki) yol += "/yetki";
        await api(yol,id ? "PUT" : "POST",veri);
        await yonetimKayitlariniGetir();
        bildirim("Kayıt kaydedildi.");
    },k.saltYetki ? r.email : "");
}

async function yonetimIslemi(e) {
    const b=e.target.closest("[data-islem]");
    if (!b || !icerik.contains(b) || b.disabled) return;
    const id=Number(b.dataset.id);
    b.disabled=true;
    try {
        if (b.dataset.islem==="ekle") yonetimFormu();
        if (b.dataset.islem==="duzenle") yonetimFormu(id);
        if (b.dataset.islem==="yenile") await yonetimKayitlariniGetir();
        if (b.dataset.islem==="sil" && confirm("Bu kayıt silinsin mi?")) {
            await api("/"+aktifYonetimBolumu+"/"+id,"DELETE");
            await yonetimKayitlariniGetir();
            bildirim("Kayıt silindi.");
        }
    } catch (hata) { bildirim(hata.message,true); }
    finally { b.disabled=false; }
}

if (yetkiKontrol(["YONETICI"])) {
    yonetimSekmeleri.forEach(b => b.onclick=()=>yonetimBolumGoster(b.dataset.bolum));
    icerik.addEventListener("click",yonetimIslemi);
    yonetimBolumGoster("raporlar");
}
