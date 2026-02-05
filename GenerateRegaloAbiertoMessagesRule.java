/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*    */ import java.io.IOException;
/*    */ import java.util.Iterator;
/*    */ import org.apache.commons.lang.StringUtils;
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
/*    */ 
/*    */ 
/*    */ 
/*    */ public class GenerateRegaloAbiertoMessagesRule
/*    */   extends GenerateVtolStoreMessageRule
/*    */   implements Rule
/*    */ {
/*    */   public String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/* 40 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class);
/*    */ 
/*    */     
/* 43 */     vtolStoreMessage.setTipo_mensaje("0");
/*    */     
/* 45 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 47 */     if (ticket.getGiftsPlan().getTypePlan() != null && (ticket.getGiftsPlan().getTypePlan()
/* 48 */       .equalsIgnoreCase("2") || ticket
/* 49 */       .getGiftsPlan().getTypePlan()
/* 50 */       .equalsIgnoreCase("3"))) {
/* 51 */       throw BcBusinessExceptionFactory.create(11192);
/*    */     }
/*    */     
/* 54 */     String accountNumber = StringUtils.leftPad(ticket.getGiftsPlan().getGiftsPlanReference().toString(), 12, false);
/*    */     
/* 56 */     vtolStoreMessage.setReferencia_ACC(accountNumber);
/*    */     
/* 58 */     vtolStoreMessage.setCodigo_trasaccion("20");
/*    */     
/* 60 */     DecimalNumber total = ticket.getTotalBalance().abs().newScale(2);
/* 61 */     vtolStoreMessage.setMonto_regular(total.toString().replaceAll("[.|,]", ""));
/*    */ 
/*    */     
/* 64 */     String campoDe38 = "";
/* 65 */     Iterator items = ticket.getItems().iterator();
/* 66 */     while (items.hasNext()) {
/* 67 */       ItemTicketLiverpool item = items.next();
/* 68 */       String code = StringUtils.leftPad(item.getItem().getInternalCode().toString(), 12, "0");
/* 69 */       int cantidad = item.getQuantity().intValue() * 100;
/* 70 */       String cant = StringUtils.leftPad(String.valueOf(cantidad), 4, "0");
/* 71 */       campoDe38 = campoDe38 + code.concat(cant);
/*    */     } 
/* 73 */     if (campoDe38.length() > 76) {
/* 74 */       campoDe38 = campoDe38.substring(0, 76);
/*    */     }
/*    */     
/*    */     try {
/* 78 */       vtolStoreMessage
/* 79 */         .setInfo_gral_t2(PackUtil.getPackedValue(StringUtils.rightPad(campoDe38, 76, "0"), 38, true));
/* 80 */     } catch (IOException e) {
/* 81 */       this.logger.error("Error:: " + e, e);
/* 82 */     } catch (Exception e) {
/* 83 */       this.logger.error("Error:: " + e, e);
/*    */     } 
/*    */     
/* 86 */     vtolStoreMessage.setConsecutivo_debito("1");
/* 87 */     super.doItMessage(context, vtolStoreMessage);
/*    */     
/* 89 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateRegaloAbiertoMessagesRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */