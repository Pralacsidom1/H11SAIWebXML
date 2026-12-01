package hu.domparse.h11sai;

import java.io.File;
import java.io.FileWriter;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class H11SAIDOMRead {
    // ide gyujtjuk a kimenetet, a vegen konzolra es fajlba is kiirjuk
    static StringBuilder out = new StringBuilder();

    public static void main(String[] args) throws Exception {
        // beolvasas + normalizalas (szomszedos text node-ok osszevonasa)
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File("H11SAIXML.xml"));
        doc.getDocumentElement().normalize();

        Element root = doc.getDocumentElement();
        line("Root element: " + root.getNodeName());
        line("");

        // a gyoker osszes kozvetlen gyerekelemen vegigmegyunk (szerviz, szerelo, ugyfel, ...)
        for (Node n = root.getFirstChild(); n != null; n = n.getNextSibling())
            if (n instanceof Element e) print(e, "");

        System.out.print(out);

        // mentes fajlba
        try (FileWriter w = new FileWriter("H11SAIXML_read.txt")) {
            w.write(out.toString());
        }
        System.out.println("Mentve: H11SAIXML_read.txt");
    }

    // blokk forma: elem neve, attributumai, majd a gyerekek "tag: ertek" alakban,
    // az osszetett gyerekeket (cim, nev) rekurzivan, beljebb huzva irjuk ki
    static void print(Element e, String ind) {
        line(ind + "Current Element: " + e.getNodeName());

        // attributumok (kulcsok es idegen kulcsok)
        NamedNodeMap at = e.getAttributes();
        for (int i = 0; i < at.getLength(); i++)
            line(ind + e.getNodeName() + " " + at.item(i).getNodeName() + ": " + at.item(i).getNodeValue());

        for (Node n = e.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (!(n instanceof Element c)) continue;
            // van-e elem gyereke -> ha igen, osszetett tulajdonsag
            boolean nested = false;
            for (Node k = c.getFirstChild(); k != null; k = k.getNextSibling()) nested |= k instanceof Element;
            if (nested) print(c, ind + "  ");
            else line(ind + c.getNodeName() + ": " + c.getTextContent().trim());
        }
        if (ind.isEmpty()) line("");
    }

    static void line(String s) {
        out.append(s).append('\n');
    }
}
