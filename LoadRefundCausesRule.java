/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.configuration;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.liverpool.bcore.daos.IRefundCausesMkpDAO;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class LoadRefundCausesRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   public String doIt(Context context) {
/* 17 */     if (context.get("refundCausesMkp") == null) {
/* 18 */       IRefundCausesMkpDAO iRefundCausesMkpDAO = (IRefundCausesMkpDAO)DaoFactory.create(IRefundCausesMkpDAO.class);
/* 19 */       context.put("refundCausesMkp", iRefundCausesMkpDAO.getRefundCausesMkp());
/*    */     } 
/*    */     
/* 22 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\configuration\LoadRefundCausesRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */