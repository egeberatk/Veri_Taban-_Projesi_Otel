const resepsiyonSekmeleri = [...document.querySelectorAll("[data-bolum]")];
const resepsiyonIcerik = $("resepsiyon-icerik");
let aktifBolum = "genel";
let veriler = {};
let istekSirasi = 0;
const bolumBilgileri = {
    genel:["Genel görünüm","Bugünkü giriş ve çıkışlar ile oda durumları."],
    rezervasyonlar:["Rezervasyonlar","Misafirlerin rezervasyonlarını oluşturun, onaylayın veya iptal edin."],
    konaklamalar:["Konaklamalar","Aktif konaklamaların ödemelerini, hizmetlerini ve çıkışlarını yönetin."],
    misafirler:["Misafirler","Kayıtlı misafir bilgilerini görüntüleyin ve yeni misafir ekleyin."],
    temizlik:["Temizlik","Temizlik görevlerini başlatın ve tamamlayın."],
    odemeler:["Ödemeler ve hizmetler","Konaklamalara ait ödeme ve ek hizmet kayıtları."]
};
const odemeYontemleri = [["nakit","Nakit"],["kart","Kart"],["havale","Havale"]];

function odaNumarasi(id) {
    return veriler.odalar?.find(o=>o.odaId===id)?.odaNumarasi || "#" + id;
}

function misafirAdi(id) {
    const m=veriler.misafirler?.find(k=>k.misafirId===id);
    return m ? m.ad+" "+m.soyad : "#"+id;
}

function personelAdi(id) {
    const p=veriler.personeller?.find(k=>k.personelId===id);
    return p ? p.ad+" "+p.soyad : "#"+id;
}

function hizmetAdi(id) {
    return veriler.hizmetler?.find(k=>k.hizmetId===id)?.hizmetAdi || "#"+id;
}

function konaklamaRezervasyonu(k) {
    return veriler.rezervasyonlar?.find(r=>r.rezervasyonId===k.rezervasyonId);
}

function toolbar(durumlar=[], varsayilan="") {
    return '<div class="toolbar"><input id="kayit-ara" type="search" aria-label="Kayıtlarda ara" placeholder="Kayıtlarda ara...">' +
        (durumlar.length ? '<select id="durum-filtre" aria-label="Durum filtresi"><option value="">Tüm durumlar</option>' +
        durumlar.map(d=>'<option value="'+guvenli(d)+'"'+(d===varsayilan?' selected':'')+'>'+guvenli(durumAdi(d))+'</option>').join("")+'</select>' : '') +
        '<button class="secondary" data-islem="yenile">Yenile</button></div>';
}

function filtrele(liste, ekMetin=()=> "") {
    const aranan=($("kayit-ara")?.value || "").toLocaleLowerCase("tr-TR");
    const durum=$("durum-filtre")?.value || "";
    return liste.filter(r=>(!durum || r.durum===durum) &&
        (Object.values(r).join(" ")+" "+ekMetin(r)).toLocaleLowerCase("tr-TR").includes(aranan));
}

async function verileriGetir(endpoints) {
    const sonuc=await Promise.all(Object.entries(endpoints).map(async ([ad,yol])=>[ad,await api(yol)]));
    return Object.fromEntries(sonuc);
}

async function resepsiyonBolumGoster(ad, mesaj = "") {
    aktifBolum=ad;
    const sira=++istekSirasi;
    bolumSec(resepsiyonSekmeleri,ad);
    $("sayfa-baslik").textContent=bolumBilgileri[ad][0];
    $("sayfa-aciklama").textContent=bolumBilgileri[ad][1];
    bildirim("");
    resepsiyonIcerik.innerHTML=bos("Bilgiler yükleniyor...");
    try {
        const yollar={
            genel:{bugun:"/raporlar/bugunku-giris-cikis",odalar:"/raporlar/oda-durumlari"},
            rezervasyonlar:{rezervasyonlar:"/rezervasyonlar",odalar:"/odalar",misafirler:"/misafirler"},
            konaklamalar:{konaklamalar:"/konaklamalar",rezervasyonlar:"/rezervasyonlar",odalar:"/odalar",misafirler:"/misafirler",hizmetler:"/ek-hizmetler"},
            misafirler:{misafirler:"/misafirler"},
            temizlik:{temizlik:"/temizlik-kayitlari",odalar:"/odalar",personeller:"/personeller"},
            odemeler:{odemeler:"/odemeler",kullanimlar:"/konaklama-hizmetleri",hizmetler:"/ek-hizmetler"}
        };
        const sonuc=await verileriGetir(yollar[ad]);
        if (sira!==istekSirasi) return;
        veriler=sonuc;
        if (ad==="genel") genelGorunum();
        if (ad==="rezervasyonlar") rezervasyonEkrani();
        if (ad==="konaklamalar") konaklamaEkrani();
        if (ad==="misafirler") misafirEkrani();
        if (ad==="temizlik") temizlikEkrani();
        if (ad==="odemeler") odemeEkrani();
        if (mesaj) bildirim(mesaj);
    } catch (hata) {
        if(sira===istekSirasi) {
            resepsiyonIcerik.innerHTML=bos("Bilgiler getirilemedi.");
            bildirim(hata.message,true);
        }
    }
}

function genelGorunum() {
    const giris=veriler.bugun.filter(r=>r.islem==="giris").length;
    const cikis=veriler.bugun.filter(r=>r.islem==="cikis").length;
    resepsiyonIcerik.innerHTML='<div class="metrics">'+metrik("Bugünkü girişler",giris)+metrik("Bugünkü çıkışlar",cikis)+
        metrik("Dolu odalar",veriler.odalar.filter(o=>o.durum==="dolu").length)+metrik("Boş odalar",veriler.odalar.filter(o=>o.durum==="bos").length)+'</div>'+
        '<div class="card"><div class="section-head"><h2>Bugünkü giriş ve çıkışlar</h2><button class="small secondary" data-islem="yenile">Yenile</button></div>'+
        tablo(["Rez. no","Misafir","Oda","İşlem","Tarih","Durum"],veriler.bugun.map(r=>[
            guvenli(r.rezervasyonId),guvenli(r.ad+" "+r.soyad),guvenli(r.odaNumarasi),guvenli(durumAdi(r.islem)),guvenli(tarih(r.tarih)),rozet(r.durum)]))+'</div>'+
        '<div class="card"><div class="section-head"><h2>Oda durumları</h2></div>'+
        tablo(["Oda","Durum","Son temizlik"],veriler.odalar.map(o=>[guvenli(o.odaNumarasi),rozet(o.durum),guvenli(tarih(o.sonTemizlikTarihi))]))+'</div>';
}

function tabloEkrani(baslik, buton, durumlar, varsayilan="") {
    resepsiyonIcerik.innerHTML='<div class="card"><div class="section-head"><h2>'+guvenli(baslik)+'</h2>'+buton+'</div>'+
        toolbar(durumlar,varsayilan)+'<div id="resepsiyon-tablo"></div><p class="table-info" id="kayit-adet"></p></div>';
    $("kayit-ara").oninput=resepsiyonTablosu;
    if($("durum-filtre")) $("durum-filtre").onchange=resepsiyonTablosu;
    resepsiyonTablosu();
}

function rezervasyonEkrani() {
    tabloEkrani("Rezervasyonlar",'<button data-islem="rez-ekle">Yeni rezervasyon</button>',
        ["beklemede","onaylandi","konakliyor","tamamlandi","iptal"]);
}

function konaklamaEkrani() {
    tabloEkrani("Konaklamalar","",["aktif","tamamlandi"],"aktif");
}

function misafirEkrani() {
    tabloEkrani("Misafirler",'<button data-islem="misafir-ekle">Yeni misafir</button>',[]);
}

function temizlikEkrani() {
    tabloEkrani("Temizlik kayıtları",'<button data-islem="temizlik-baslat">Temizlik başlat</button>',["devam_ediyor","tamamlandi"]);
}

function resepsiyonTablosu() {
    let basliklar=[], satirlar=[];
    if(aktifBolum==="rezervasyonlar") {
        const liste=filtrele(veriler.rezervasyonlar,r=>misafirAdi(r.misafirId)+" "+odaNumarasi(r.odaId))
            .sort((a,b)=>b.rezervasyonId-a.rezervasyonId);
        basliklar=["Rez. no","Misafir","Oda","Giriş","Çıkış","Durum","İşlemler"];
        satirlar=liste.map(r=>{
            let butonlar=islemButonu("Tutar","tutar",r.rezervasyonId);
            if(r.durum==="beklemede") butonlar+=islemButonu("Onayla","onayla",r.rezervasyonId,"");
            if(["beklemede","onaylandi"].includes(r.durum)) butonlar+=islemButonu("İptal","iptal",r.rezervasyonId,"danger");
            if(r.durum==="onaylandi" && r.girisTarihi<=gunDegeri() && r.cikisTarihi>gunDegeri())
                butonlar+=islemButonu("Check-in","check-in",r.rezervasyonId,"");
            return [guvenli(r.rezervasyonId),guvenli(misafirAdi(r.misafirId)),guvenli(odaNumarasi(r.odaId)),
                guvenli(tarih(r.girisTarihi)),guvenli(tarih(r.cikisTarihi)),rozet(r.durum),butonlar];
        });
    }
    if(aktifBolum==="konaklamalar") {
        const liste=filtrele(veriler.konaklamalar,k=>{
            const r=konaklamaRezervasyonu(k);
            return r ? misafirAdi(r.misafirId)+" "+odaNumarasi(r.odaId) : "";
        }).sort((a,b)=>b.konaklamaId-a.konaklamaId);
        basliklar=["Konaklama","Rez. no","Misafir","Oda","Gerçek giriş","Gerçek çıkış","Durum","İşlemler"];
        satirlar=liste.map(k=>{
            const r=konaklamaRezervasyonu(k);
            let butonlar=islemButonu("Tutar","tutar",k.rezervasyonId);
            if(k.durum==="aktif") butonlar+=islemButonu("Ödeme","odeme",k.konaklamaId)+
                islemButonu("Hizmet","hizmet",k.konaklamaId)+islemButonu("Check-out","check-out",k.konaklamaId,"");
            return [guvenli(k.konaklamaId),guvenli(k.rezervasyonId),guvenli(r?misafirAdi(r.misafirId):"—"),
                guvenli(r?odaNumarasi(r.odaId):"—"),guvenli(tarih(k.gercekGiris)),guvenli(tarih(k.gercekCikis)),rozet(k.durum),butonlar];
        });
    }
    if(aktifBolum==="misafirler") {
        basliklar=["Misafir ID","Ad soyad","E-posta","Telefon","Hesap"];
        satirlar=filtrele(veriler.misafirler).map(m=>[guvenli(m.misafirId),guvenli(m.ad+" "+m.soyad),
            guvenli(m.email||"—"),guvenli(m.telefon||"—"),guvenli(m.kullaniciId?"Kayıtlı":"Resepsiyon kaydı")]);
    }
    if(aktifBolum==="temizlik") {
        basliklar=["Kayıt","Oda","Personel","Başlangıç","Bitiş","Durum","Açıklama","İşlemler"];
        satirlar=filtrele(veriler.temizlik,t=>odaNumarasi(t.odaId)+" "+personelAdi(t.personelId)).sort((a,b)=>b.temizlikId-a.temizlikId)
            .map(t=>[guvenli(t.temizlikId),guvenli(odaNumarasi(t.odaId)),guvenli(personelAdi(t.personelId)),
                guvenli(tarih(t.baslangicZamani)),guvenli(tarih(t.bitisZamani)),rozet(t.durum),guvenli(t.aciklama||"—"),
                t.durum==="devam_ediyor"?islemButonu("Tamamla","temizlik-tamamla",t.temizlikId,""):"—"]);
    }
    $("resepsiyon-tablo").innerHTML=tablo(basliklar,satirlar);
    $("kayit-adet").textContent=satirlar.length+" kayıt";
}

function odemeEkrani() {
    resepsiyonIcerik.innerHTML='<div class="card"><div class="section-head"><h2>Ödeme kayıtları</h2><button class="secondary small" data-islem="yenile">Yenile</button></div>'+
        tablo(["Ödeme ID","Rez. no","Tutar","Yöntem","Durum","Tarih"],veriler.odemeler.slice().sort((a,b)=>b.odemeId-a.odemeId)
        .map(o=>[guvenli(o.odemeId),guvenli(o.rezervasyonId),guvenli(para(o.tutar)),guvenli(durumAdi(o.odemeYontemi)),rozet(o.durum),guvenli(tarih(o.odemeTarihi))]))+'</div>'+
        '<div class="card"><div class="section-head"><h2>Ek hizmet kayıtları</h2></div>'+
        tablo(["Kayıt","Konaklama","Hizmet","Adet","Birim fiyat","Toplam","Tarih"],veriler.kullanimlar.slice().sort((a,b)=>b.kullanimId-a.kullanimId)
        .map(h=>[guvenli(h.kullanimId),guvenli(h.konaklamaId),guvenli(hizmetAdi(h.hizmetId)),guvenli(h.adet),guvenli(para(h.birimFiyat)),
            guvenli(para(h.birimFiyat*h.adet)),guvenli(tarih(h.kullanimTarihi))]))+'</div>';
}

async function rezervasyonFormu() {
    if(!veriler.misafirler.length) throw new Error("Önce misafir kaydı oluşturun.");
    const form=formAc("Yeni rezervasyon",[
        {ad:"misafirId",etiket:"Misafir",tip:"select",sayisal:true,secenekler:secenekler(veriler.misafirler,"misafirId",m=>m.ad+" "+m.soyad+(m.email?" · "+m.email:""))},
        {ad:"girisTarihi",etiket:"Giriş",tip:"date",deger:gunDegeri(),min:gunDegeri()},
        {ad:"cikisTarihi",etiket:"Çıkış",tip:"date",deger:gunDegeri(1),min:gunDegeri(1)},
        {ad:"odaId",etiket:"Müsait oda",tip:"select",sayisal:true,secenekler:[]}
    ],async veri=>{
        await api("/rezervasyonlar","POST",veri);
        await resepsiyonBolumGoster("rezervasyonlar","Rezervasyon oluşturuldu. Onay bekliyor.");
    },"Giriş ve çıkış tarihlerini seçerek müsait odaları görüntüleyin.");
    let sira=0;
    async function secimleriYukle() {
        const no=++sira;
        const giris=form.elements.girisTarihi.value;
        const cikis=form.elements.cikisTarihi.value;
        const select=form.elements.odaId;
        select.innerHTML='<option value="">Odalar aranıyor...</option>';
        select.disabled=true;
        form.querySelector('[type="submit"]').disabled=true;
        bildirim("",false,"modal-hata");
        try {
            if(!giris || !cikis || giris<gunDegeri() || cikis<=giris) throw new Error("Geçerli bir tarih aralığı seçin.");
            const odalar=await api("/odalar/musait?"+new URLSearchParams({giris,cikis}));
            if(no!==sira || !form.isConnected) return;
            select.innerHTML='<option value="">'+(odalar.length?"Oda seçin":"Müsait oda yok")+'</option>'+
                odalar.map(o=>'<option value="'+guvenli(o.odaId)+'">'+guvenli(o.odaNumarasi+" · "+o.tipAdi)+'</option>').join("");
        } catch(hata) {
            if(no===sira && form.isConnected) {
                select.innerHTML='<option value="">Oda bulunamadı</option>';
                bildirim(hata.message,true,"modal-hata");
            }
        } finally {
            if(no===sira && form.isConnected) {
                select.disabled=false;
                form.querySelector('[type="submit"]').disabled=false;
            }
        }
    }
    form.elements.girisTarihi.onchange=secimleriYukle;
    form.elements.cikisTarihi.onchange=secimleriYukle;
    await secimleriYukle();
}

function misafirFormu() {
    formAc("Yeni misafir",[
        {ad:"ad",etiket:"Ad",maxlength:45},{ad:"soyad",etiket:"Soyad",maxlength:45},
        {ad:"email",etiket:"E-posta",tip:"email",maxlength:100,gerekli:false},
        {ad:"telefon",etiket:"Telefon",maxlength:20,gerekli:false}
    ],async veri=>{
        await api("/misafirler","POST",veri);
        await resepsiyonBolumGoster("misafirler","Misafir kaydı oluşturuldu.");
    });
}

async function tutarGoster(id) {
    const r=await api("/rezervasyonlar/"+id+"/tutar");
    bilgiAc("Rezervasyon #"+id,[["Toplam",para(r.toplam)],["Ödenen",para(r.odenen)],["Kalan",para(r.kalan)]]);
}

async function odemeFormu(id) {
    const k=veriler.konaklamalar.find(r=>r.konaklamaId===id);
    const tutar=await api("/rezervasyonlar/"+k.rezervasyonId+"/tutar");
    if(tutar.kalan<=0) throw new Error("Bu konaklamanın kalan borcu yok.");
    formAc("Ödeme kaydı",[
        {ad:"tutar",etiket:"Tutar (TL)",tip:"number",min:0.01,max:tutar.kalan,step:0.01,deger:tutar.kalan},
        {ad:"odemeYontemi",etiket:"Ödeme yöntemi",tip:"select",secenekler:odemeYontemleri}
    ],async veri=>{
        await api("/odemeler","POST",{...veri,rezervasyonId:k.rezervasyonId});
        await resepsiyonBolumGoster("konaklamalar","Ödeme kaydedildi.");
    },"Kalan borç: "+para(tutar.kalan));
}

function hizmetFormu(id) {
    const hizmetler=veriler.hizmetler.filter(h=>h.durum==="aktif");
    if(!hizmetler.length) throw new Error("Aktif ek hizmet bulunamadı.");
    formAc("Ek hizmet ekle",[
        {ad:"hizmetId",etiket:"Hizmet",tip:"select",sayisal:true,secenekler:secenekler(hizmetler,"hizmetId",h=>h.hizmetAdi+" · "+para(h.ucret))},
        {ad:"adet",etiket:"Adet",tip:"number",min:1,step:1,deger:1}
    ],async veri=>{
        await api("/konaklama-hizmetleri","POST",{...veri,konaklamaId:id});
        await resepsiyonBolumGoster("konaklamalar","Ek hizmet kaydedildi.");
    });
}

async function cikisFormu(id) {
    const k=veriler.konaklamalar.find(r=>r.konaklamaId===id);
    const tutar=await api("/rezervasyonlar/"+k.rezervasyonId+"/tutar");
    formAc("Check-out işlemi",[
        {ad:"odemeYontemi",etiket:"Kalan ödeme yöntemi",tip:"select",secenekler:odemeYontemleri}
    ],async veri=>{
        const r=await api("/konaklamalar/"+id+"/check-out","POST",veri);
        await resepsiyonBolumGoster("konaklamalar","Check-out tamamlandı. Toplam: "+para(r.toplam)+
            " · Kaydedilen yeni ödeme: "+para(r.yeniOdeme)+". Oda temizliğe alındı.");
    },"Toplam: "+para(tutar.toplam)+" · Kalan: "+para(tutar.kalan)+". Çıkış işlemi konaklamayı kapatır.");
}

function temizlikFormu() {
    const odalar=veriler.odalar.filter(o=>o.durum==="temizlikte" &&
        !veriler.temizlik.some(t=>t.odaId===o.odaId && t.durum==="devam_ediyor"));
    const personel=veriler.personeller.filter(p=>p.aktifMi);
    if(!odalar.length) throw new Error("Temizlik bekleyen oda bulunmuyor.");
    if(!personel.length) throw new Error("Aktif personel bulunmuyor.");
    formAc("Temizlik başlat",[
        {ad:"odaId",etiket:"Oda",tip:"select",sayisal:true,secenekler:secenekler(odalar,"odaId",o=>o.odaNumarasi)},
        {ad:"personelId",etiket:"Personel",tip:"select",sayisal:true,secenekler:secenekler(personel,"personelId",p=>p.ad+" "+p.soyad+" · "+p.gorev)},
        {ad:"aciklama",etiket:"Açıklama",tip:"textarea",maxlength:255,gerekli:false}
    ],async veri=>{
        await api("/temizlik-kayitlari","POST",veri);
        await resepsiyonBolumGoster("temizlik","Temizlik başlatıldı.");
    });
}

async function resepsiyonIslemi(e) {
    const b=e.target.closest("[data-islem]");
    if(!b || !resepsiyonIcerik.contains(b) || b.disabled) return;
    const id=Number(b.dataset.id);
    const islem=b.dataset.islem;
    b.disabled=true;
    try {
        if(islem==="yenile") await resepsiyonBolumGoster(aktifBolum);
        if(islem==="rez-ekle") await rezervasyonFormu();
        if(islem==="misafir-ekle") misafirFormu();
        if(islem==="tutar") await tutarGoster(id);
        if(islem==="onayla" && confirm("Rezervasyon onaylansın mı?")) {
            await api("/rezervasyonlar/"+id+"/onayla","PUT");
            await resepsiyonBolumGoster("rezervasyonlar","Rezervasyon onaylandı.");
        }
        if(islem==="iptal" && confirm("Rezervasyon iptal edilsin mi?")) {
            await api("/rezervasyonlar/"+id+"/iptal","PUT");
            await resepsiyonBolumGoster("rezervasyonlar","Rezervasyon iptal edildi.");
        }
        if(islem==="check-in" && confirm("Misafir için check-in yapılsın mı?")) {
            const k=await api("/konaklamalar/check-in","POST",{rezervasyonId:id});
            await resepsiyonBolumGoster("konaklamalar","Check-in tamamlandı. Konaklama no: "+k.konaklamaId);
        }
        if(islem==="odeme") await odemeFormu(id);
        if(islem==="hizmet") hizmetFormu(id);
        if(islem==="check-out") await cikisFormu(id);
        if(islem==="temizlik-baslat") temizlikFormu();
        if(islem==="temizlik-tamamla" && confirm("Temizlik tamamlandı mı? Oda boş durumuna geçecektir.")) {
            await api("/temizlik-kayitlari/"+id+"/tamamla","PUT");
            await resepsiyonBolumGoster("temizlik","Temizlik tamamlandı. Oda tekrar müsait.");
        }
    } catch(hata) { bildirim(hata.message,true); }
    finally { b.disabled=false; }
}

if(yetkiKontrol(["RESEPSIYON","YONETICI"])) {
    $("yonetici-link").hidden=oturum().rol!=="YONETICI";
    resepsiyonSekmeleri.forEach(b=>b.onclick=()=>resepsiyonBolumGoster(b.dataset.bolum));
    resepsiyonIcerik.addEventListener("click",resepsiyonIslemi);
    resepsiyonBolumGoster("genel");
}
