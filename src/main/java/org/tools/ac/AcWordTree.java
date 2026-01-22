package org.tools.ac;

import org.core.CollectionUtil;
import org.tools.SkipChar;

import java.io.Serializable;
import java.util.*;
import java.util.function.Predicate;

/**
 * AC自动机
 *
 * @author JFC2024
 */
public class AcWordTree extends HashMap<Character, AcWordTree> implements Serializable {

    private static final long serialVersionUID = -2627509352702990152L;
    /**
     * 字符过滤规则，通过定义字符串过滤规则，过滤不需要的字符，当accept为false时，此字符不参与匹配
     */
    private Predicate<Character> charFilter = SkipChar::isNotStopChar;

    public AcWordTree() {
    }

    /**
     * 设置字符过滤规则，通过定义字符串过滤规则，过滤不需要的字符<br>
     * 当accept为false时，此字符不参与匹配
     *
     * @param charFilter 过滤函数
     * @return this
     * @since 5.2.0
     */
    public AcWordTree setCharFilter(Predicate<Character> charFilter) {
        this.charFilter = charFilter;
        return this;
    }

    private static class Node {
        private String end;
        private boolean useEnd;

        public Node(String end, boolean isEnd) {
            this.end = end;
        }

        private Node fail;
        private Map<Character, Node> next;

        private Node() {
            fail = null;
            end = null;
            next = CollectionUtil.newHashMap(16);
        }
    }

    /**
     * 批量添加敏感词
     *
     * @param dirtyWords 敏感词集合
     */
    public AcWordTree addWords(Collection<String> dirtyWords) {
        if (!(dirtyWords instanceof Set)) {
            dirtyWords = new HashSet<>(dirtyWords);
        }
        for (String word : dirtyWords) {
            addWord(word);
        }

        return this;
    }

    /**
     * 增加一组单词
     *
     * @param words 单词数组
     * @return this
     */
    public AcWordTree addWords(String... words) {
        for (String word : CollectionUtil.newHashSet(words)) {
            addWord(word);
        }
        return this;
    }

    /**
     * 添加单词，使用默认类型
     *
     * @param word 单词
     * @return this
     */
    public AcWordTree addWord(String word) {
        final Predicate<Character> charFilter = this.charFilter;
        insert(word);
        build();
        return this;
    }


    private final Node root = new Node();

    /**
     * 将敏感词字典构建，前缀树
     *
     * @param e
     */
    private void insert(String e) {
        char[] chars = e.toCharArray();
        Node cur = root;
        Node next;
        char currentChar = 0;
        for (int i = 0; i < chars.length; i++) {
            currentChar = chars[i];
            //只处理合法字符
            if (!charFilter.test(currentChar)) {
                continue;
            }
            next = cur.next.get(currentChar);
            if (next == null) {
                next = new Node();
                next.next = CollectionUtil.newHashMap(16);
                cur.next.put(chars[i], next);
            }
            cur = next;
        }
        cur.end = e;
    }

    /**
     * 设置 fail 指针
     */
    private void build() {
        Queue<Node> queue = new LinkedList<Node>();
        queue.add(root);
        Node cur = root;
        Node cfail = null;
        while (!queue.isEmpty()) {
            cur = queue.poll();
            for (char c : cur.next.keySet()) {
                cur.next.get(c).fail = root;
                cfail = cur.fail;
                while (cfail != null) {
                    if (cfail.next.containsKey(c)) {
                        cur.next.get(c).fail = cfail.next.get(c);
                        break;
                    }
                    cfail = cfail.fail;
                }
                queue.add(cur.next.get(c));
            }
        }
    }

    /**
     * 找出所有匹配的关键字
     * @param content
     * @return 敏感词列表
     */
    private Set<String> allWords(String content) {
        char[] c = content.toCharArray();
        Node cur = root;
        Node follow = null;
        Set<String> res = new HashSet<>();
        for (int i = 0; i < c.length; i++) {
            //如果当前字符在这条路上没有匹配出来，就随着fail方向跳向下一条路经
            while ((!cur.next.containsKey(c[i])) && cur != root) {
                cur = cur.fail;
            }
            //1、已经匹配出来，可以向下继续匹配
            //2、到根节点都没有匹配上，从根节点向下匹配
            cur = cur.next.containsKey(c[i]) ? cur.next.get(c[i]) : root;
            follow = cur;
            while (follow != root) {
                if (follow.useEnd) {
                    break;
                }
                if (follow.end != null) {
                    res.add(follow.end);
                    follow.useEnd = true;
                }
                follow = follow.fail;
            }
        }
        return res;
    }
    /**
     * 找出所有匹配的关键字
     * @param content
     * @return 敏感词列表
     */
    private List<String> oneWords(String content) {
        char[] c = content.toCharArray();
        Node cur = root;
        Node follow = null;
        List<String> res = new ArrayList<>();
        for (int i = 0; i < c.length; i++) {
            //如果当前字符在这条路上没有匹配出来，就随着fail方向跳向下一条路经
            while ((!cur.next.containsKey(c[i])) && cur != root) {
                cur = cur.fail;
            }
            //1、已经匹配出来，可以向下继续匹配
            //2、到根节点都没有匹配上，从根节点向下匹配
            cur = cur.next.getOrDefault(c[i], root);
            follow = cur;
            while (follow != root) {
                if (follow.useEnd) {
                    break;
                }
                if (follow.end != null) {
                    res.add(follow.end);
                    return res;
                }
                follow = follow.fail;
            }
        }
        return res;
    }


    /**
     * 找出所有匹配的关键字
     *
     * @param content 被检查的文本
     * @return 匹配的词列表
     */
    public Set<String> matchAllWords(String content) {
        return allWords(content);
    }

    /**
     * 判断文章中是否包含敏感词
     *
     * @param content 文章
     * @return 包含返回 true 否则false
     */
    public boolean containWord(String content) {
        return !matchWord(content).isEmpty();
    }


    /**
     * 获得第一个匹配的敏感词
     *
     * @param text 被检查的文本
     * @return 匹配到的敏感词
     */
    public String  matchWord(String text) {
        if (null == text) {
            return null;
        }
        final List<String>  matchAll = oneWords(text);
        return matchAll.get(0);
    }


    /**
     * 清除所有的词,
     * 此方法调用后, AcWordTree将被清空
     * THREAD_LOCAL 也将清空
     */
    @Override
    public void clear() {
        super.clear();
    }

}
