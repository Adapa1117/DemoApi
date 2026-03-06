package com.example.demoapi.repo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeeRepositoryImpl implements EmployeeRepositoryCustom{

        @PersistenceContext
        private EntityManager entityManager;


        @Override
        public Page<Map> findDataReport(String name, List<String> ids, Pageable pageable) {
            StringBuilder queryBuild=new StringBuilder( "SELECT e.uuid, e.name, e.email, e.mobile, e.department, e.designation, e.status, e.created_at " +
                    "FROM employee e WHERE 1=1 ");
            if(ids!=null && !ids.isEmpty()){
                queryBuild.append("AND e.uuid IN (:ids)");
            }
            if(name != null && !name.isEmpty()){
                queryBuild.append(" AND LOWER(e.name) LIKE LOWER(CONCAT('%',:name,'%')) ");
            }

            queryBuild.append(" ORDER BY e.created_at DESC ");
            String sql=queryBuild.toString();
            String countSql="SELECT COUNT(*) FROM ( "+sql+") AS count_alias";

            Query query=entityManager.createNativeQuery(sql);
            Query countQuery=entityManager.createNativeQuery(countSql);

            if(ids!=null && !ids.isEmpty()){
                query.setParameter("ids",ids);
                countQuery.setParameter("ids",ids);
            }
            if(name!=null && !name.isEmpty()){
                query.setParameter("name",name);
                countQuery.setParameter("name",name);
            }
            query.setFirstResult((int)pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());

            List<Object[]> resultList=query.getResultList();
            int total=((Long)countQuery.getSingleResult()).intValue();

            List<Map> resultMap=new ArrayList<Map>();
            for(Object[] row:resultList){
                Map map=new HashMap();
                map.put("uuid",row[0]);
                map.put("name",row[1]);
                map.put("email",row[2]);
                map.put("mobile",row[3]);
                map.put("department",row[4]);
                map.put("designation",row[5]);
                map.put("status",row[6]);
                map.put("created_at",row[7]);
                resultMap.add(map);
            }
            return new PageImpl<>(resultMap,pageable,total);

        }
    }

//            if(name!=null && !name.isEmpty()){
//                queryBuild.append(" AND LOWER(e.name)LIKE LOWER(CONCAT('%',:name,'%')) ");
//            }

