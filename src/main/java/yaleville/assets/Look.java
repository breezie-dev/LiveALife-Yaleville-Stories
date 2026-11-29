package yaleville.assets;

import java.util.Set;

/*
 * Penampilan satu karakter pixel: gaya rambut, palet, jenis pakaian, dan aksesori.
 *
 * @param hair   gaya rambut (BOB, MESSY, SHORT, SPIKY, BUN, LONG, LOWBUN, ELDER, PIGTAILS, PONYTAIL, CURLY, BRAID)
 * @param lower  bawahan: PANTS, SKIRT, LONG (rok/sarung panjang), SHORTS (celana pendek), DRESS (gaun berlis)
 * @param outfit jenis atasan: PLAIN, BLOUSE, COAT, TRACKSUIT, APRON, CARDIGAN, KEBAYA, BATIK, VEST, DRESS, LEGEND,
 *               FESTIVAL, serta pakaian dari aset pemain: GAUN, KAOS, JERSEY, TANKTOP
 * @param extras aksesori: glasses, mustache, beard, headband, peci, caping, hairclip, flower
 * @param hat    topi kosmetik (hat_jerami, hat_baret, hat_bintang, hat_pet, hat_kupluk, hat_bucket) atau null
 * @param bag    tas kosmetik (bag_selempang, bag_penjelajah) atau null
 */
public record Look(String id, String hair, int hairColor, int skin, int eye,
                   int top, int accent, int bottom, int shoes,
                   String lower, String outfit, Set<String> extras, String hat, String bag, int jacket) {

    public boolean has(String extra) { 
        return extras.contains(extra); 
    }

    public Look withHat(String h) {
        return new Look(id, hair, hairColor, skin, eye, top, accent, bottom, shoes, lower, outfit, extras, h, bag, jacket);
    }

    public Look withBag(String b) {
        return new Look(id, hair, hairColor, skin, eye, top, accent, bottom, shoes, lower, outfit, extras, hat, b, jacket);
    }

    public Look withJacket(int j) {
        return new Look(id, hair, hairColor, skin, eye, top, accent, bottom, shoes, lower, outfit, extras, hat, bag, j);
    }

    public Look withOutfit(String o, int topColor, int accentColor, int bottomColor, String lowerType) {
        return new Look(id, hair, hairColor, skin, eye, topColor, accentColor, bottomColor, shoes, lowerType, o, extras, hat, bag, jacket);
    }

    public Look withLower(String lowerType, int bottomColor) {
        return new Look(id, hair, hairColor, skin, eye, top, accent, bottomColor, shoes, lowerType, outfit, extras, hat, bag, jacket);
    }

    public Look withShoes(int shoeColor) {
        return new Look(id, hair, hairColor, skin, eye, top, accent, bottom, shoeColor, lower, outfit, extras, hat, bag, jacket);
    }

    // Kunci cache unik
    public String key() {
        return id + "|" + hair + "|" + hairColor + "|" + top + "|" + accent + "|" + bottom + "|" + shoes + "|" + lower + "|" + outfit
                + "|" + hat + "|" + bag + "|" + jacket;
    }
}
