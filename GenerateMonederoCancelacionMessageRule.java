/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*     */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateMonederoCancelacionMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */   implements Rule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  31 */     (new ContextAssertions(context)).mandatory("userName", String.class)
/*  32 */       .mandatory("transaction", TicketLiverpool.class)
/*  33 */       .optional("reverseMessage", Boolean.class);
/*     */     
/*  35 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  37 */     List listPayments = ticket.getPayments();
/*     */     
/*  39 */     if (listPayments != null) {
/*  40 */       Iterator iListPayments = listPayments.iterator();
/*  41 */       while (iListPayments.hasNext()) {
/*  42 */         PaymentTransaction paymentTransaction = iListPayments.next();
/*     */         
/*  44 */         Integer gsaTenderId = ((TerminalTenderConfigLiverpool)paymentTransaction.getTender()).getGsaId();
/*     */         
/*  46 */         if (gsaTenderId.intValue() == ConstantsLiverpoolModel.TenderConstants.VALE_MONEDERO_GSA.intValue() || ticket.isVirtualSplit()) {
/*     */           
/*  48 */           DecimalNumber change = calculateChange((Ticket)ticket, paymentTransaction.getAmount());
/*     */ 
/*     */           
/*  51 */           ticket.setChange(change);
/*     */           
/*  53 */           Boolean reverse = context.getBoolean("reverseMessage", Boolean.FALSE);
/*     */ 
/*     */           
/*  56 */           if (reverse.booleanValue()) {
/*  57 */             vtolStoreMessage.setTipo_mensaje("4");
/*     */           } else {
/*  59 */             vtolStoreMessage.setTipo_mensaje("0");
/*     */           } 
/*     */           
/*  62 */           vtolStoreMessage.setCodigo_trasaccion("92");
/*     */           
/*  64 */           String userName = (String)context.get("userName");
/*     */           
/*  66 */           ByteArrayOutputStream result = new ByteArrayOutputStream();
/*     */           
/*     */           try {
/*  69 */             result.write(
/*  70 */                 PackUtil.getPackedValue(StringUtils.leftPad(userName, 8, "0"), 4, true));
/*  71 */             result.write(PackUtil.getPackedValue(
/*  72 */                   StringUtils.leftPad(ticket.getOriginalTrxNumber(), 4, "0"), 2, true));
/*  73 */             result.write(PackUtil.getPackedValue(StringUtils.rightPad("", 64, "0"), 32, true));
/*  74 */             vtolStoreMessage.setInfo_gral_t2(result.toByteArray());
/*  75 */           } catch (BcBusinessException e) {
/*  76 */             this.logger.error("GenerateMonederoCancelacionMessageRule - Error: " + e, (Throwable)e);
/*  77 */           } catch (IOException e) {
/*  78 */             this.logger.error("GenerateMonederoCancelacionMessageRule - Error: " + e, e);
/*  79 */           } catch (Exception e) {
/*  80 */             this.logger.error("GenerateMonederoCancelacionMessageRule - Error: " + e, e);
/*     */           } 
/*     */           
/*  83 */           vtolStoreMessage.setConsecutivo_debito("1");
/*  84 */           super.doItMessage(context, vtolStoreMessage);
/*  85 */           return null;
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/*  90 */     context.put("vtolStoreMessage", null);
/*     */     
/*  92 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private DecimalNumber calculateChange(Ticket ticket, DecimalNumber totalVale) {
/* 106 */     DecimalNumber transactionTotalAux = ticket.getTotal().abs();
/*     */     
/* 108 */     DecimalNumber change = totalVale.sub(transactionTotalAux);
/* 109 */     if (change.less(DecimalNumber.ZERO)) {
/* 110 */       change = DecimalNumber.ZERO;
/*     */     }
/* 112 */     return change;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateMonederoCancelacionMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */