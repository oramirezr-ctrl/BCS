/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper.VtolStoreHelper;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ public class InitializeVtolStoreRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 12 */   private Logger logger = Logger.getLogger(InitializeVtolStoreRule.class);
/*    */   
/*    */   protected String doIt(Context context) {
/* 15 */     String vtolOption = System.getProperty("vtol");
/* 16 */     if (vtolOption == null || !vtolOption.equals("off")) {
/*    */       
/*    */       try {
/*    */         
/* 20 */         VtolStoreHelper.getCurrent();
/* 21 */       } catch (Exception e) {
/* 22 */         this.logger.error("No se pudo inicializar VtolStore:" + e, e);
/* 23 */         throw BcBusinessExceptionFactory.create(51209);
/*    */       } 
/*    */     }
/*    */ 
/*    */     
/* 28 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\vtolstore\InitializeVtolStoreRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */