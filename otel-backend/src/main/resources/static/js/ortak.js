const $ = id => document.getElementById(id);

function guvenli(deger) {
    return String(deger ?? "").replace(/[&<>"']/g, harf =>
        ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"})[harf]);
}

function oturum() {
    try {
        return JSON.parse(sessionStorage.getItem("otelOturum"));
    } catch {
        return null;
    }
}

function panelAdresi(rol) {
    return {MISAFIR: "/misafir.html", RESEPSIYON: "/resepsiyon.html", YONETICI: "/yonetici.html"}[rol] || "/";
}

function cikisYap() {
    sessionStorage.removeItem("otelOturum");
    location.href = "/";
}

function yetkiKontrol(roller) {
    const kullanici = oturum();
    if (!kullanici?.token || !roller.includes(kullanici.rol)) {
        location.replace(kullanici?.token ? panelAdresi(kullanici.rol) : "/");
        return false;
    }
    if ($("hesap-email")) $("hesap-email").textContent = kullanici.email;
    if ($("hesap-rol")) $("hesap-rol").textContent = durumAdi(kullanici.rol);
    $("cikis")?.addEventListener("click", cikisYap);
    return true;
}

async function api(yol, method = "GET", veri) {
    const headers = {Accept: "application/json"};
    const giris = oturum();
    if (giris?.token && !yol.startsWith("/auth/")) headers.Authorization = "Bearer " + giris.token;
    const ayarlar = {method, headers};
    if (veri !== undefined) {
        headers["Content-Type"] = "application/json";
        ayarlar.body = JSON.stringify(veri);
    }
    let cevap;
    try {
        cevap = await fetch("/api" + yol, ayarlar);
    } catch {
        throw new Error("Sunucuya bağlanılamadı. Spring Boot'un çalıştığını kontrol edin.");
    }
    const text = await cevap.text();
    let sonuc = null;
    if (text) {
        try { sonuc = JSON.parse(text); } catch { sonuc = null; }
    }
    if (!cevap.ok) {
        if (cevap.status === 401 && !yol.startsWith("/auth/")) {
            sessionStorage.removeItem("otelOturum");
            if (location.pathname !== "/") location.replace("/");
        }
        throw new Error(sonuc?.mesaj || sonuc?.message || ({
            400: "Girilen bilgileri kontrol edin.",
            401: "Giriş bilgileri hatalı veya oturum süresi dolmuş.",
            403: "Bu işlem için yetkiniz yok.",
            404: "Kayıt bulunamadı.",
            409: "İşlem mevcut bilgilerle çakışıyor."
        }[cevap.status] || "İşlem tamamlanamadı (" + cevap.status + ")."));
    }
    return sonuc;
}

function bildirim(mesaj, hata = false, hedef = "bildirim") {
    const alan = $(hedef);
    if (!alan) return;
    alan.textContent = mesaj;
    alan.hidden = !mesaj;
    alan.classList.toggle("error", hata);
    if (mesaj && hedef === "bildirim") alan.scrollIntoView({behavior:"smooth", block:"nearest"});
}

function para(tutar) {
    return new Intl.NumberFormat("tr-TR", {style:"currency", currency:"TRY", maximumFractionDigits:2}).format(Number(tutar || 0));
}

function tarih(deger) {
    if (!deger) return "—";
    if (/^\d{4}-\d{2}-\d{2}$/.test(deger)) {
        const [yil, ay, gun] = deger.split("-");
        return gun + "." + ay + "." + yil;
    }
    const gun = new Date(deger);
    return Number.isNaN(gun.getTime()) ? String(deger) : gun.toLocaleString("tr-TR", {dateStyle:"short", timeStyle:"short"});
}

function gunDegeri(ek = 0) {
    const d = new Date();
    d.setDate(d.getDate() + ek);
    return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2,"0") + "-" + String(d.getDate()).padStart(2,"0");
}

function durumAdi(durum) {
    return {beklemede:"Beklemede", onaylandi:"Onaylandı", konakliyor:"Konaklıyor", tamamlandi:"Tamamlandı",
        iptal:"İptal", bos:"Boş", dolu:"Dolu", temizlikte:"Temizlikte", bakimda:"Bakımda",
        aktif:"Aktif", pasif:"Pasif", devam_ediyor:"Devam ediyor", basarili:"Başarılı",
        MISAFIR:"Misafir", RESEPSIYON:"Resepsiyon", YONETICI:"Yönetici", nakit:"Nakit", kart:"Kart", havale:"Havale",
        giris:"Giriş", cikis:"Çıkış", INSERT:"Ekleme", UPDATE:"Güncelleme", DELETE:"Silme"}[durum] || durum || "—";
}

function rozet(durum) {
    const sinif = /^[a-z_]+$/.test(durum || "") ? durum : "";
    return '<span class="badge ' + sinif + '">' + guvenli(durumAdi(durum)) + '</span>';
}

function bos(mesaj = "Gösterilecek kayıt yok.") {
    return '<div class="empty">' + guvenli(mesaj) + '</div>';
}

function tablo(basliklar, satirlar) {
    if (!satirlar.length) return bos();
    return '<div class="table-wrap"><table><thead><tr>' + basliklar.map(b => '<th>' + guvenli(b) + '</th>').join("") +
        '</tr></thead><tbody>' + satirlar.map(s => '<tr>' + s.map((v, i) => '<td' +
        (basliklar[i] === "İşlemler" ? ' class="actions"' : '') + '>' + v + '</td>').join("") + '</tr>').join("") + '</tbody></table></div>';
}

function islemButonu(yazi, islem, id, tur = "secondary") {
    return '<button type="button" class="small ' + guvenli(tur) + '" data-islem="' + guvenli(islem) +
        '" data-id="' + guvenli(id) + '">' + guvenli(yazi) + '</button>';
}

function secenekler(liste, idAlan, yazi) {
    return liste.map(k => [k[idAlan], yazi(k)]);
}

function formAlani(a) {
    const ortak = ' name="' + guvenli(a.ad) + '"' + (a.gerekli === false ? '' : ' required');
    const deger = a.deger ?? "";
    if (a.tip === "checkbox") {
        return '<label class="check-field"><input type="checkbox" name="' + guvenli(a.ad) + '"' +
            (deger ? ' checked' : '') + '>' + guvenli(a.etiket) + '</label>';
    }
    if (a.tip === "select") {
        return '<label>' + guvenli(a.etiket) + '<select' + ortak + '><option value="">Seçiniz</option>' +
            (a.secenekler || []).map(([v,t]) => '<option value="' + guvenli(v) + '"' +
            (String(v) === String(deger) ? ' selected' : '') + '>' + guvenli(t) + '</option>').join("") + '</select></label>';
    }
    if (a.tip === "textarea") return '<label class="full">' + guvenli(a.etiket) + '<textarea' + ortak +
        (a.maxlength ? ' maxlength="' + a.maxlength + '"' : '') + '>' + guvenli(deger) + '</textarea></label>';
    return '<label>' + guvenli(a.etiket) + '<input type="' + guvenli(a.tip || "text") + '"' + ortak +
        ' value="' + guvenli(deger) + '"' +
        (a.min !== undefined ? ' min="' + guvenli(a.min) + '"' : '') +
        (a.max !== undefined ? ' max="' + guvenli(a.max) + '"' : '') +
        (a.step !== undefined ? ' step="' + guvenli(a.step) + '"' : '') +
        (a.maxlength ? ' maxlength="' + a.maxlength + '"' : '') + '></label>';
}

function modalAc(baslik, icerik) {
    const modal = $("modal");
    $("modal-baslik").textContent = baslik;
    $("modal-icerik").innerHTML = icerik;
    modal.showModal();
    return modal;
}

function formAc(baslik, alanlar, kaydet, aciklama = "") {
    const modal = modalAc(baslik, (aciklama ? '<p class="muted">' + guvenli(aciklama) + '</p>' : '') +
        '<div id="modal-hata" class="notice error" hidden role="alert"></div><form id="modal-form">' +
        '<div class="form-grid">' + alanlar.map(formAlani).join("") + '</div><div class="dialog-actions">' +
        '<button class="secondary" type="button" id="modal-vazgec">Vazgeç</button><button type="submit">Kaydet</button></div></form>');
    const form = $("modal-form");
    $("modal-vazgec").onclick = () => modal.close();
    form.onsubmit = async e => {
        e.preventDefault();
        const veri = {};
        for (const alan of alanlar) {
            const input = form.elements[alan.ad];
            veri[alan.ad] = alan.tip === "checkbox" ? input.checked :
                input.value === "" ? null : (alan.sayisal || alan.tip === "number") ? Number(input.value) : input.value.trim();
        }
        const buton = form.querySelector('[type="submit"]');
        buton.disabled = true;
        try {
            await kaydet(veri);
            modal.close();
        } catch (hata) {
            bildirim(hata.message, true, "modal-hata");
        } finally { buton.disabled = false; }
    };
    return form;
}

function bilgiAc(baslik, satirlar) {
    modalAc(baslik, '<div class="detail-list">' + satirlar.map(([a,b]) =>
        '<div><span>' + guvenli(a) + '</span><strong>' + guvenli(b) + '</strong></div>').join("") +
        '</div><div class="dialog-actions"><button type="button" id="bilgi-kapat" class="secondary">Kapat</button></div>');
    $("bilgi-kapat").onclick = () => $("modal").close();
}

function metrik(baslik, deger) {
    return '<div class="metric"><small>' + guvenli(baslik) + '</small><strong>' + guvenli(deger) + '</strong></div>';
}

function bolumSec(butonlar, ad) {
    butonlar.forEach(b => {
        const aktif = b.dataset.bolum === ad;
        b.classList.toggle("active", aktif);
        if (aktif) b.setAttribute("aria-current", "page");
        else b.removeAttribute("aria-current");
    });
}
