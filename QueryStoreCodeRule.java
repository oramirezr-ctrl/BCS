/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.configuration;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.liverpool.bcore.daos.IApplicationServicesDAO;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ public class QueryStoreCodeRule
/*    */   extends BusinessAbstractRule {
/*    */   protected String doIt(Context context) {
/* 12 */     String storeId = (String)context.get("storeCode");
/* 13 */     if (StringUtils.isEmpty(storeId)) {
/* 14 */       IApplicationServicesDAO applicationServicesDAO = (IApplicationServicesDAO)DaoFactory.create(IApplicationServicesDAO.class);
/* 15 */       context.put("storeCode", applicationServicesDAO.readStoreID(storeId));
/*    */     } 
/*    */     
/* 18 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\configuration\QueryStoreCodeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */