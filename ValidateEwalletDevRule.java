/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataListRequiredException;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateEwalletDevRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 22 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 24 */     if (ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/*    */       try {
/* 26 */         (new ContextAssertions(context)).mandatory("ewalletSelected", String.class);
/* 27 */       } catch (Exception e) {
/* 28 */         List requestList = new ArrayList();
/* 29 */         requestList.add(Messages.get("ewallet.card.description"));
/* 30 */         requestList.add(Messages.get("ewallet.loyalty.description"));
/*    */         
/* 32 */         FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("ewalletSelected", "alphanumeric");
/*    */         
/* 34 */         fieldRequest.putAdditionalInformation("labelTitle", 
/* 35 */             Messages.get("label.required.labelEwalletSelectedTitle"));
/* 36 */         fieldRequest.putAdditionalInformation("indexRequired", Boolean.TRUE);
/*    */         
/* 38 */         throw new BcAdditionalDataListRequiredException(requestList, fieldRequest);
/*    */       } 
/*    */     }
/*    */ 
/*    */     
/* 43 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidateEwalletDevRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */