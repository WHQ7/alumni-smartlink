package com.alumni.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 类别相似度矩阵
 * 用于计算不同类别之间的相似度
 */
public class CategorySimilarityMatrix {
    
    private static final Map<String, Map<String, Double>> similarityMatrix = new HashMap<>();
    
    static {
        String[] categories = {"创业合作", "求职内推", "项目合作", "技能交换", "资源共享", "投资融资", "导师指导", "其他"};
        
        double[][] similarities = {
            {1.0, 0.3, 0.8, 0.2, 0.6, 0.7, 0.4, 0.1},
            {0.3, 1.0, 0.4, 0.2, 0.1, 0.2, 0.5, 0.1},
            {0.8, 0.4, 1.0, 0.3, 0.5, 0.4, 0.3, 0.1},
            {0.2, 0.2, 0.3, 1.0, 0.4, 0.1, 0.6, 0.1},
            {0.6, 0.1, 0.5, 0.4, 1.0, 0.3, 0.2, 0.1},
            {0.7, 0.2, 0.4, 0.1, 0.3, 1.0, 0.3, 0.1},
            {0.4, 0.5, 0.3, 0.6, 0.2, 0.3, 1.0, 0.1},
            {0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 1.0}
        };
        
        for (int i = 0; i < categories.length; i++) {
            Map<String, Double> row = new HashMap<>();
            for (int j = 0; j < categories.length; j++) {
                row.put(categories[j], similarities[i][j]);
            }
            similarityMatrix.put(categories[i], row);
        }
    }
    
    /**
     * 获取两个类别之间的相似度
     * @param category1 类别1
     * @param category2 类别2
     * @return 相似度分数 (0.0 - 1.0)
     */
    public static double getSimilarity(String category1, String category2) {
        if (category1 == null || category2 == null) {
            return 0.0;
        }
        
        Map<String, Double> row = similarityMatrix.get(category1);
        if (row == null) {
            return category1.equals(category2) ? 1.0 : 0.1;
        }
        
        Double similarity = row.get(category2);
        if (similarity == null) {
            return category1.equals(category2) ? 1.0 : 0.1;
        }
        
        return similarity;
    }
    
    /**
     * 获取所有类别
     * @return 类别集合
     */
    public static Set<String> getAllCategories() {
        return similarityMatrix.keySet();
    }
}
