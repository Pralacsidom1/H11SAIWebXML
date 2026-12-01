package hu.domparse.h11sai;

import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;

public class H11SAIDOMModify {
    public static void main(String[] args) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File("H11SAIXML.xml"));
        doc.getDocumentElement().normalize();

        // a) sz2 szerelo oraberemelese 10%-kal
        Element sz2 = byId(doc.getElementsByTagName("szerelo"), "id", "sz2");
        Node oraber = sz2.getElementsByTagName("oraber").item(0);
        int regi = Integer.parseInt(oraber.getTextContent().trim());
        oraber.setTextContent(String.valueOf(regi * 110 / 100));
        System.out.println("a) sz2 oraber: " + regi + " -> " + oraber.getTextContent());

        // b) f1 forgalmi ervenyessegenek meghosszabbitasa (sikeres muszaki vizsga)
        Element f1 = byId(doc.getElementsByTagName("forgalmi"), "id", "f1");
        Node erv = f1.getElementsByTagName("ervenyes").item(0);
        System.out.print("b) f1 ervenyes: " + erv.getTextContent() + " -> ");
        erv.setTextContent("2028-05-14");
        System.out.println(erv.getTextContent());

        // c) uj javitas felvetele (u3 autoja, sz2 szerelo) - a gyoker vegere kerul, a javitasok utan
        Element j = doc.createElement("javitas");
        j.setAttribute("id", "j5");
        j.setAttribute("auto", "MNO-321");
        j.setAttribute("szerelo", "sz2");
        add(doc, j, "datum", "2026-12-01");
        add(doc, j, "leiras", "klima javitas");
        add(doc, j, "munkaora", "3");
        add(doc, j, "ar", "65000");
        doc.getDocumentElement().appendChild(j);
        System.out.println("c) uj javitas: j5 MNO-321 sz2 klima javitas 65000 Ft");

        // d) s1 szerviz masodik telefonszamanak torlese (tobberteku tulajdonsag egy erteke)
        Element s1 = byId(doc.getElementsByTagName("szerviz"), "id", "s1");
        Node tel = s1.getElementsByTagName("telefon").item(1);
        System.out.println("d) s1 torolt telefon: " + tel.getTextContent());
        s1.removeChild(tel);

        // e) KLM-456 auto atfestese
        Element a = byId(doc.getElementsByTagName("auto"), "rendszam", "KLM-456");
        Node szin = a.getElementsByTagName("szin").item(0);
        System.out.print("e) KLM-456 szin: " + szin.getTextContent() + " -> ");
        szin.setTextContent("kek");
        System.out.println(szin.getTextContent());

        // whitespace-only text node-ok torlese, hogy az INDENT ne hagyjon ures sorokat
        NodeList all = doc.getElementsByTagName("*");
        for (int i = 0; i < all.getLength(); i++)
            for (Node n = all.item(i).getFirstChild(), nx; n != null; n = nx) {
                nx = n.getNextSibling();
                if (n.getNodeType() == Node.TEXT_NODE && n.getTextContent().isBlank()) n.getParentNode().removeChild(n);
            }

        // modositott dokumentum kiirasa konzolra es fajlba
        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        System.out.println();
        t.transform(new DOMSource(doc), new StreamResult(System.out));
        t.transform(new DOMSource(doc), new StreamResult(new File("H11SAIXML_mod.xml")));
        System.out.println("\nMentve: H11SAIXML_mod.xml");
    }

    // uj gyerekelem szoveggel
    static void add(Document doc, Element parent, String tag, String val) {
        Element c = doc.createElement(tag);
        c.setTextContent(val);
        parent.appendChild(c);
    }

    static Element byId(NodeList l, String attr, String val) {
        for (int i = 0; i < l.getLength(); i++)
            if (((Element) l.item(i)).getAttribute(attr).equals(val)) return (Element) l.item(i);
        return null;
    }
}
