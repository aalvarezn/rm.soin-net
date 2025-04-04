package com.soin.sgrm.model.pos;


import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

public class PTreeProcessor {
    public static PTreeNode buildTree(List<Map<String, Object>> flatList) {
        Map<Integer, PTreeNode> nodeMap = new HashMap<>();
        PTreeNode root = null;

        // Primero, crear los nodos
        for (Map<String, Object> row : flatList) {
            int id = (int) row.get("childrenId");
            String release = (String) row.get("children");
            String status = (String) row.get("status");

            nodeMap.put(id, new PTreeNode(release, id, status));
        }

        // Relacionar los nodos entre sí
        for (Map<String, Object> row : flatList) {
            Integer parentId = (Integer) row.get("fatherId");
            Integer childId = (Integer) row.get("childrenId");

            PTreeNode childNode = nodeMap.get(childId);

            if (parentId == null) {
                root = childNode; // Es el nodo raíz
            } else {
            	PTreeNode parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    parentNode.addDependency(childNode);
                }
            }
        }

        return root;
    }

    public static String toJson(PTreeNode root) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
    }
    
    public static String toJsonForest(Map<String, PTreeNode> forest) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(forest);
    }
}
