/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.exception.BcAdditionalDataChoiceException;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.Iterator;
/*    */ import java.util.List;
/*    */ import org.apache.commons.lang.ArrayUtils;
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
/*    */ public class ValidateCorporatedDilisaRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 37 */     String cardType = (String)context.get("cardPaymentCardType");
/* 38 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 39 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 41 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */     
/* 43 */     if (!storeOptions.isValidarDILISAcorporativa()) {
/* 44 */       return null;
/*    */     }
/* 46 */     if (inputDto == null) {
/* 47 */       return null;
/*    */     }
/* 49 */     boolean hayBeneficiosMonedero = hayBeneficiosMonedero(ticket);
/* 50 */     if (cardType != null && (cardType.equalsIgnoreCase("dilisa") || cardType
/* 51 */       .equalsIgnoreCase("dilisaSuburbia") || cardType
/* 52 */       .equalsIgnoreCase("bancariaPropiaSuburbia") || cardType
/* 53 */       .equalsIgnoreCase("bancariaPropia"))) {
/* 54 */       String[] logos = storeOptions.getCorporateDILISAlogos();
/* 55 */       String paymentLogo = inputDto.getLogo();
/*    */       
/* 57 */       if (logos != null && paymentLogo != null && ArrayUtils.contains((Object[])logos, paymentLogo)) {
/* 58 */         if (hayBeneficiosMonedero) {
/*    */           try {
/* 60 */             (new ContextAssertions(context)).mandatory("dilisaCorporateAccepted", Boolean.class);
/*    */           }
/* 62 */           catch (Exception e) {
/* 63 */             FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("dilisaCorporateAccepted", "boolean");
/*    */             
/* 65 */             throw new BcAdditionalDataChoiceException(fieldRequest, ConstantsLiverpool.ChoiceType.CHOICE_BUTTON);
/*    */           } 
/*    */           
/* 68 */           Boolean accepted = (Boolean)context.get("dilisaCorporateAccepted");
/* 69 */           if (!accepted.booleanValue()) {
/* 70 */             throw BcBusinessExceptionFactory.create(11170);
/*    */           }
/*    */         } 
/* 73 */         inputDto.setDilisaCorporated(true);
/*    */       } 
/*    */     } 
/*    */ 
/*    */     
/* 78 */     return null;
/*    */   }
/*    */   
/*    */   private boolean hayBeneficiosMonedero(TicketLiverpool ticket) {
/* 82 */     List items = ticket.getItems();
/* 83 */     Iterator i = items.iterator();
/* 84 */     boolean hayBeneficios = false;
/* 85 */     while (i.hasNext()) {
/* 86 */       ItemTicketLiverpool item = i.next();
/* 87 */       if (item.getLoyaltyBenefits() != null && item.getLoyaltyBenefits().size() > 0) {
/* 88 */         hayBeneficios = true;
/*    */       }
/*    */     } 
/* 91 */     return hayBeneficios;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCorporatedDilisaRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */