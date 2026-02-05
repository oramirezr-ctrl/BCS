/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.jms;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.transactions.helper.SendTLOGHelper;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.FileAccessUtil;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.slf4j.Logger;
/*    */ import org.slf4j.LoggerFactory;
/*    */ 
/*    */ public class EnqueueMessageRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 14 */   private static final Logger logger = LoggerFactory.getLogger(EnqueueMessageRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 18 */     if (Util.isImplGsaFiles()) {
/* 19 */       return null;
/*    */     }
/*    */ 
/*    */     
/* 23 */     String tlog = (String)context.get("tlog");
/* 24 */     if (tlog != null) {
/* 25 */       if (Util.isImplJmsFiles()) {
/*    */         
/* 27 */         logger.debug("Se va a ir por canal JMS");
/* 28 */         FileAccessUtil.sendTlog(context, tlog);
/*    */       } else {
/* 30 */         logger.debug("Se va por otro canal");
/* 31 */         SendTLOGHelper.getCurrent(context).saveTlog(true, tlog, context, null);
/*    */       } 
/*    */     } else {
/* 34 */       logger.debug("El Tlog es nulo");
/*    */     } 
/*    */     
/* 37 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\jms\EnqueueMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */