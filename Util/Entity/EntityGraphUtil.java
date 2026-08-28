package local.p9x.Util.Entity;


//import jakarta.persistence.EntityGraph;
//import jakarta.persistence.Subgraph;

import jakarta.persistence.EntityGraph;
import jakarta.persistence.Subgraph;
import java.util.HashMap;

public class EntityGraphUtil {
     public static EntityGraph<?> createEntityGraphWithPatterns(EntityGraph<?> entityGraph, String... patterns) {
         HashMap<String, Subgraph<?>> subgraphMap = new HashMap<>();
         for (String s : patterns) {
             if (!s.contains(".")) {
                 entityGraph.addAttributeNodes(s); //add to root
             } else {
                 String[] arrgs = s.split("\\.");
                 for (int i = 0; i < arrgs.length; i++) {
                     if (i < arrgs.length - 1) {
                         if(subgraphMap.get(arrgs[i])==null){
                             if(i==0){
                                 subgraphMap.put(arrgs[i], entityGraph.addSubgraph(arrgs[i]));
                             }else{
                                 Subgraph subgraph = subgraphMap.get(arrgs[i-1]).addSubgraph(arrgs[i]);
                                 subgraphMap.put(arrgs[i], subgraph);
                             }
                         }else{
                             //do nothing
                         }
                     } else if (i == arrgs.length - 1) {
                         if(subgraphMap.get(arrgs[i-1])!=null){
                             subgraphMap.get(arrgs[i-1]).addAttributeNodes(arrgs[i]);
                         }else{
                             //may be no use
                             subgraphMap.get(arrgs[i-2]).addSubgraph(arrgs[i-1]).addAttributeNodes(arrgs[i]);
                         }

                     }
                 }
             }
         };
         return entityGraph;
     }
}
