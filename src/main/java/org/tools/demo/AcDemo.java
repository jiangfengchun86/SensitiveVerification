package org.tools.demo;

import org.tools.ac.AcWordTree;

import java.util.HashSet;
import java.util.Set;

/**
 * @author JFC2024
 */
public class AcDemo {
    public static void main(String[] args) {
        // 敏感词库
        Set<String> dirtyWords = new HashSet<>();
        dirtyWords.add("垃圾");
        dirtyWords.add("狗屎");
        AcWordTree acWordTree = new AcWordTree();
        acWordTree.addWords(dirtyWords);
        Set<String> dirtyWord = acWordTree.matchAllWords("小狗可爱,狗屎臭");
        for (String s : dirtyWord) {
            System.out.printf(s);
        }

    }
}
