package hu.domparse.h11sai;

import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

// lekerdezesek csak DOM-mal (getElementsByTagName, getAttribute), xPath nelkul
public class H11SAIDOMQuery {
    public static void main(String[] args) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File("H11SAIXML.xml"));
        doc.getDocumentElement().normalize();

        NodeList szervizek = doc.getElementsByTagName("szerviz");
        NodeList szerelok = doc.getElementsByTagName("szerelo");
        NodeList ugyfelek = doc.getElementsByTagName("ugyfel");
        NodeList autok = doc.getElementsByTagName("auto");
        NodeList forgalmik = doc.getElementsByTagName("forgalmi");
        NodeList javitasok = doc.getElementsByTagName("javitas");

        // a) Horvath Gabor (u1) autoi: auto ugyfel FK == u1
        System.out.println("a) Horvath Gabor autoi:");
        for (int i = 0; i < autok.getLength(); i++) {
            Element a = (Element) autok.item(i);
            if (a.getAttribute("ugyfel").equals("u1"))
                System.out.println("  " + a.getAttribute("rendszam") + " " + text(a, "marka") + " " + text(a, "tipus"));
        }

        // b) motorhoz erto szerelok es a szervizuk neve (tobberteku szakterulet + szerviz FK feloldasa)
        System.out.println("b) Motoros szerelok:");
        for (int i = 0; i < szerelok.getLength(); i++) {
            Element sz = (Element) szerelok.item(i);
            NodeList szak = sz.getElementsByTagName("szakterulet");
            for (int j = 0; j < szak.getLength(); j++)
                if (szak.item(j).getTextContent().trim().equals("motor")) {
                    Element szerviz = byId(szervizek, "id", sz.getAttribute("szerviz"));
                    System.out.println("  " + text(sz, "nev") + " (" + text(szerviz, "nev") + ")");
                }
        }

        // c) 100000 Ft feletti javitasok, auto + szerelo nevevel (M:N kapcsolat mindket oldala)
        System.out.println("c) 100000 Ft feletti javitasok:");
        for (int i = 0; i < javitasok.getLength(); i++) {
            Element j = (Element) javitasok.item(i);
            if (Integer.parseInt(text(j, "ar")) > 100000) {
                Element a = byId(autok, "rendszam", j.getAttribute("auto"));
                Element sz = byId(szerelok, "id", j.getAttribute("szerelo"));
                System.out.println("  " + j.getAttribute("id") + " " + text(j, "leiras") + " - " + text(a, "marka") + " "
                        + text(a, "tipus") + ", " + text(sz, "nev") + ", " + text(j, "ar") + " Ft");
            }
        }

        // d) javitasi koltseg osszesen autonkent
        System.out.println("d) Javitasi koltseg autonkent:");
        for (int i = 0; i < autok.getLength(); i++) {
            Element a = (Element) autok.item(i);
            int sum = 0;
            for (int k = 0; k < javitasok.getLength(); k++) {
                Element j = (Element) javitasok.item(k);
                if (j.getAttribute("auto").equals(a.getAttribute("rendszam"))) sum += Integer.parseInt(text(j, "ar"));
            }
            System.out.println("  " + a.getAttribute("rendszam") + ": " + sum + " Ft");
        }

        // e) 2026-ban lejaro forgalmik es a tulajdonos neve (forgalmi -> auto -> ugyfel)
        System.out.println("e) 2026-ban lejaro forgalmik:");
        for (int i = 0; i < forgalmik.getLength(); i++) {
            Element f = (Element) forgalmik.item(i);
            if (text(f, "ervenyes").startsWith("2026")) {
                Element a = byId(autok, "rendszam", f.getAttribute("auto"));
                Element u = byId(ugyfelek, "id", a.getAttribute("ugyfel"));
                System.out.println("  " + f.getAttribute("id") + " " + a.getAttribute("rendszam") + " lejar: "
                        + text(f, "ervenyes") + ", tulajdonos: " + text(u, "vezeteknev") + " " + text(u, "keresztnev"));
            }
        }
    }

    // elso tag szovege
    static String text(Element e, String tag) {
        return e.getElementsByTagName(tag).item(0).getTextContent().trim();
    }

    // kulcs alapjan keresunk elemet a listaban (FK feloldasa)
    static Element byId(NodeList l, String attr, String val) {
        for (int i = 0; i < l.getLength(); i++)
            if (((Element) l.item(i)).getAttribute(attr).equals(val)) return (Element) l.item(i);
        return null;
    }
}
