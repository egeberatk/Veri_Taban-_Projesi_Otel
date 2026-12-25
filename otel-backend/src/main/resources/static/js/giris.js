function ekranDegistir(kayit) {
    $("giris-alani").hidden = kayit;
    $("kayit-alani").hidden = !kayit;
    bildirim("");
}

$("kayit-ac").onclick = () => ekranDegistir(true);
$("giris-ac").onclick = () => ekranDegistir(false);

async function oturumBaslat(event, yol) {
    event.preventDefault();
    const form = event.currentTarget;
    const buton = form.querySelector("button[type=submit]");
    buton.disabled = true;
    bildirim("");
    try {
        const veri = Object.fromEntries(new FormData(form));
        if ("telefon" in veri && !veri.telefon.trim()) veri.telefon = null;
        const cevap = await api(yol, "POST", veri);
        if (!cevap?.token || !["MISAFIR","RESEPSIYON","YONETICI"].includes(cevap.rol)) {
            throw new Error("Hesap rolü geçerli değil.");
        }
        sessionStorage.setItem("otelOturum", JSON.stringify(cevap));
        location.href = panelAdresi(cevap.rol);
    } catch (hata) {
        bildirim(hata.message, true);
    } finally { buton.disabled = false; }
}

$("giris-form").onsubmit = e => oturumBaslat(e, "/auth/login");
$("kayit-form").onsubmit = e => oturumBaslat(e, "/auth/register");
