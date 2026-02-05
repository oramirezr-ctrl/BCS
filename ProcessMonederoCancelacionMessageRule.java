/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.ProcessMessageAbstractRule;
/*    */ import java.util.ArrayList;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessMonederoCancelacionMessageRule
/*    */   extends ProcessMessageAbstractRule
/*    */ {
/*    */   static Class array$B;
/*    */   
/*    */   protected String doIt(Context context) {
/* 26 */     (new ContextAssertions(context)).optional("vtolStoreResponse", (array$B == null) ? (array$B = class$("[B")) : array$B);
/*    */ 
/*    */     
/* 29 */     if (context.get("vtolStoreResponse") != null) {
/*    */       
/* 31 */       byte[] response = (byte[])context.get("vtolStoreResponse");
/*    */ 
/*    */       
/* 34 */       int responseCode = (new Integer(ProcessMessageAbstractRule.getResponseCode(response))).intValue();
/*    */ 
/*    */       
/* 37 */       String responseMessage = ProcessMessageAbstractRule.getResponseValue(response);
/*    */       
/* 39 */       if (responseCode != 1) {
/* 40 */         ArrayList resp = new ArrayList();
/* 41 */         resp.add(new Integer(responseCode));
/* 42 */         resp.add(responseMessage);
/* 43 */         throw BcBusinessExceptionFactory.create(11013, resp.toArray());
/*    */       } 
/*    */     } 
/*    */     
/* 47 */     return null;
/*    */   }
/*    */   
/*    */   static Class class$(String x0) {
/*    */     try {
/*    */       return Class.forName(x0);
/*    */     } catch (ClassNotFoundException classNotFoundException) {
/*    */       throw (new NoClassDefFoundError()).initCause(classNotFoundException);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ProcessMonederoCancelacionMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */