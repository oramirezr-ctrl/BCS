/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper;
/*    */ 
/*    */ public class WarningHelper
/*    */   implements IWarningHelper {
/*    */   private static IWarningHelper instance;
/*    */   
/*    */   public static synchronized void setInstance(IWarningHelper instance) {
/*  8 */     WarningHelper.instance = instance;
/*    */   }
/*    */   
/*    */   public static synchronized IWarningHelper getInstance() {
/* 12 */     if (instance == null)
/* 13 */       instance = new WarningHelper(); 
/* 14 */     return instance;
/*    */   }
/*    */   
/*    */   public static synchronized void showWarning(String message) {
/* 18 */     getInstance().showWarningHelper(message);
/*    */   }
/*    */   
/*    */   public static synchronized void closeWarning() {
/* 22 */     getInstance().closeWarningHelper();
/*    */   }
/*    */   
/*    */   public void showWarningHelper(String message) {}
/*    */   
/*    */   public void closeWarningHelper() {}
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\vtolstore\helper\WarningHelper.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */