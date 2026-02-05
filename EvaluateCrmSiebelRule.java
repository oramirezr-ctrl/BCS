/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.util.TrackUtil;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.util.Iterator;
/*    */ import org.apache.log4j.Logger;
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
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class EvaluateCrmSiebelRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 35 */   protected Logger logger = Logger.getLogger(getClass());
/*    */   
/*    */   protected String doIt(Context context) {
/* 38 */     (new ContextAssertions(context)).optional("transaction", TicketLiverpool.class)
/* 39 */       .optional("isRedemtionSiebel", Boolean.class)
/* 40 */       .optional("isCancelSiebel", Boolean.class);
/*    */     
/* 42 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 44 */     if (ticket != null && !ticket.isTrainingModeFlag()) {
/* 45 */       boolean isRedencion = context.getBool("isRedemtionSiebel");
/* 46 */       boolean isCancel = context.getBool("isCancelSiebel");
/*    */ 
/*    */       
/* 49 */       if (!isRedencion && !isCancel && 
/* 50 */         ticket.getType().is(TransactionSubtype.SALE)) {
/* 51 */         String account = null;
/* 52 */         String nombre = "";
/* 53 */         if (ticket.getPayments() != null && ticket.getPayments().size() > 0) {
/* 54 */           Iterator iPayment = ticket.getPayments().iterator();
/* 55 */           while (iPayment.hasNext()) {
/* 56 */             PaymentTransaction payment = iPayment.next();
/* 57 */             TerminalTenderConfigLiverpool tender = (TerminalTenderConfigLiverpool)payment.getTender();
/* 58 */             if (tender.getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.DILISA_TENDER_GSA.intValue() || tender
/* 59 */               .getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.BANCARIA_PROPIA_SUBURBIA_TENDER_GSA.intValue() || tender
/* 60 */               .getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.DILISA_SUBURBIA_TENDER_GSA.intValue() || tender
/* 61 */               .getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.LPC_TENDER_GSA.intValue()) {
/* 62 */               account = (String)payment.getAdditionalData("account");
/*    */ 
/*    */               
/* 65 */               InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)payment.getAdditionalData("ad_InputDto");
/* 66 */               if (inputDto != null && inputDto.getTrack1() != null && inputDto.getTrack2() != null) {
/*    */                 
/*    */                 try {
/*    */                   
/* 70 */                   TrackUtil trackutil = new TrackUtil(new String(inputDto.getTrack1(), "ISO-8859-1"), new String(inputDto.getTrack2(), "ISO-8859-1"));
/* 71 */                   if (trackutil.getUser() != null)
/* 72 */                     nombre = trackutil.getUser(); 
/* 73 */                 } catch (Exception e) {
/* 74 */                   this.logger.error(e, e);
/*    */                 } 
/*    */               }
/*    */               
/* 78 */               if (nombre.equals("") && inputDto != null && inputDto.getNombre() != null && 
/* 79 */                 !inputDto.getNombre().equals("")) {
/* 80 */                 nombre = Util.getUserCard(inputDto.getNombre());
/*    */               }
/*    */ 
/*    */               
/*    */               break;
/*    */             } 
/*    */           } 
/*    */         } 
/*    */         
/* 89 */         if (account != null) {
/* 90 */           context.put("accountCrmSiebel", account);
/* 91 */           context.put("userCrmSiebel", nombre);
/* 92 */           context.put("eicRequestType", new Integer(6));
/*    */         } 
/*    */       } 
/*    */     } 
/*    */ 
/*    */ 
/*    */     
/* 99 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\EvaluateCrmSiebelRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */