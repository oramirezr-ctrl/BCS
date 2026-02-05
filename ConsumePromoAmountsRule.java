/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.promo.ItemOriginalPlans;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolPaymentPlan;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.promo.ProratedPromoPaymentPlan;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ConsumePromoAmountsRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  37 */   private final Logger logger = Logger.getLogger(ConsumePromoAmountsRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  41 */     (new ContextAssertions(context)).optional("transaction", TicketLiverpool.class);
/*     */     
/*  43 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  45 */     if (ticket != null) {
/*  46 */       if (!context.getBool("isWebCardCie_Bmer", Boolean.FALSE.booleanValue()) && 
/*  47 */         ticket.getType().is(TransactionSubtype.RETURN) && ticket
/*  48 */         .getCDPRefoundAvailable().booleanValue() && 
/*  49 */         !context.getBoolean("devRobustValidPaymentPlan", Boolean.FALSE).booleanValue()) {
/*  50 */         return null;
/*     */       }
/*     */ 
/*     */       
/*  54 */       if (ticket.getItemsWithoutAnnulled() != null && ticket.getItemsWithoutAnnulled().size() > 0) {
/*  55 */         Iterator it = ticket.getItemsWithoutAnnulled().iterator();
/*  56 */         while (it.hasNext()) {
/*  57 */           ItemTicketLiverpool item = it.next();
/*  58 */           item.setTotalProratedPaymentPlan(DecimalNumber.ZERO);
/*  59 */           item.setProratedPaymentPlan(new ArrayList());
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/*  64 */       if (ticket.getPayments() != null && ticket.getPayments().size() > 0) {
/*  65 */         StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  66 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */         
/*  68 */         Iterator it = ticket.getPayments().iterator();
/*  69 */         while (it.hasNext()) {
/*  70 */           PaymentTransaction lastPayment = it.next();
/*  71 */           TerminalTenderConfigLiverpool tcc = (TerminalTenderConfigLiverpool)lastPayment.getTender();
/*     */           
/*  73 */           Integer lastGsaTender = tcc.getGsaId();
/*  74 */           String lastPlanId = (String)lastPayment.getAdditionalData("planId");
/*     */           
/*  76 */           boolean isCardPayment = (((TerminalTenderConfigLiverpool)lastPayment.getTender()).getTender().getType().getId().intValue() == 4);
/*     */           
/*  78 */           if (isCardPayment && (lastPlanId == null || !StringUtils.isNumeric(lastPlanId))) {
/*  79 */             this.logger.debug("PlanId invalido: " + lastPlanId);
/*  80 */             throw BcBusinessExceptionFactory.create(11406);
/*     */           } 
/*     */ 
/*     */           
/*  84 */           Integer lastInstallment = (Integer)lastPayment.getAdditionalData("installments");
/*  85 */           if (context.getBool("isExternalPromoPaymentPlan", false)) {
/*  86 */             String tlogMsg = "";
/*  87 */             if (context.get("tlogMessage") != null) {
/*  88 */               tlogMsg = (String)context.get("tlogMessage");
/*     */             }
/*  90 */             String tlogMessageCRM3 = "";
/*  91 */             if (context.get("tlogMessageCRM3") != null) {
/*  92 */               tlogMessageCRM3 = context.getString("tlogMessageCRM3");
/*     */             }
/*  94 */             consumeExternalPromoAmounts(ticket, lastPayment, lastGsaTender, lastPlanId, lastInstallment, tlogMsg, tlogMessageCRM3);
/*     */             
/*     */             continue;
/*     */           } 
/*  98 */           LiverpoolPaymentPlan lastPaymentPlanDTO = (LiverpoolPaymentPlan)lastPayment.getAdditionalData("ad_paymentDTO");
/*     */           
/* 100 */           String lastPaymentPlanPresDif = (String)lastPayment.getAdditionalData("ad_paymentPlanPresDif");
/* 101 */           consumePromoAmountsPayment(ticket, lastPaymentPlanDTO, lastPayment, lastGsaTender, lastPlanId, lastInstallment, lastPaymentPlanPresDif);
/*     */ 
/*     */ 
/*     */           
/* 105 */           returnProratedPromoPaymentPlan(ticket, lastPayment, lastGsaTender, lastPlanId, lastInstallment, terminalDao, context, storeOptions);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 113 */     return null;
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
/*     */ 
/*     */ 
/*     */   
/*     */   private void consumePromoAmountsPayment(TicketLiverpool ticket, LiverpoolPaymentPlan paymentPlanDTO, PaymentTransaction payment, Integer gsaTender, String planId, Integer installment, String paymentPlanPresDif) {
/* 130 */     if (paymentPlanDTO == null || paymentPlanDTO.getPaymentPlanToShowDTO() == null) {
/*     */       return;
/*     */     }
/*     */     
/* 134 */     DecimalNumber paymentAmount = payment.getAmount();
/*     */     
/* 136 */     Map map = paymentPlanDTO.getPaymentPlanToShowDTO().getAppliedMap();
/* 137 */     if (map == null) {
/*     */       return;
/*     */     }
/*     */ 
/*     */     
/* 142 */     Iterator i = paymentPlanDTO.getPaymentPlanToShowDTO().getAppliedOrderList().iterator();
/*     */     
/* 144 */     while (i.hasNext() && paymentAmount.doubleValue() > 0.0D) {
/*     */       
/* 146 */       Map.Entry line = i.next();
/* 147 */       Integer seq = (Integer)line.getKey();
/* 148 */       ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)ticket.getItemTicket(seq.intValue());
/*     */       
/* 150 */       if (itemTicket != null && !itemTicket.getCanceledItem()) {
/*     */ 
/*     */         
/* 153 */         DecimalNumber residual = itemTicket.getExtendedPrice();
/*     */ 
/*     */         
/* 156 */         residual = residual.sub(itemTicket.getTotalProratedTotalDiscount().abs());
/*     */ 
/*     */         
/* 159 */         residual = residual.sub(itemTicket.getDiscountPromoTotal().abs());
/*     */ 
/*     */         
/* 162 */         residual = residual.sub(itemTicket.getTotalProratedPaymentPlan());
/*     */ 
/*     */ 
/*     */         
/* 166 */         residual = residual.sub(itemTicket.getTotalProratedFirstDayPayment());
/*     */ 
/*     */ 
/*     */         
/* 170 */         if (residual.doubleValue() > 0.0D) {
/*     */ 
/*     */           
/* 173 */           ProratedPromoPaymentPlan promo = new ProratedPromoPaymentPlan();
/* 174 */           Integer bankGsaId = (Integer)payment.getAdditionalData().get("bankGsaId");
/* 175 */           if (bankGsaId != null) {
/* 176 */             gsaTender = bankGsaId;
/*     */           }
/* 178 */           promo.setGsaTender(gsaTender);
/* 179 */           promo.setInstallment(installment);
/* 180 */           promo.setPlanId(Integer.valueOf(planId));
/* 181 */           promo.setAmount(DecimalNumber.ZERO);
/* 182 */           promo.setTlogDescriptor(paymentPlanDTO.getDescriptionTlog());
/* 183 */           promo.setPrinterDescriptor(paymentPlanDTO.getDescriptionPrint());
/* 184 */           promo.setPaymentPlanPresDif(paymentPlanPresDif);
/* 185 */           promo.setConditionParticipant(paymentPlanDTO.getConditionParticipant());
/* 186 */           promo.setAccount(paymentPlanDTO.getAccountPromo());
/* 187 */           DecimalNumber residualToApply = DecimalNumber.ZERO;
/*     */           
/* 189 */           validateAppliedPlans(ticket, promo, itemTicket);
/*     */ 
/*     */ 
/*     */           
/* 193 */           if (paymentAmount.doubleValue() >= residual.doubleValue()) {
/* 194 */             residualToApply = residual;
/*     */           } else {
/* 196 */             residualToApply = paymentAmount;
/*     */           } 
/*     */           
/* 199 */           itemTicket
/* 200 */             .setTotalProratedPaymentPlan(itemTicket.getTotalProratedPaymentPlan().add(residualToApply));
/* 201 */           promo.setAmount(promo.getAmount().add(residualToApply));
/* 202 */           paymentAmount = paymentAmount.sub(residualToApply);
/* 203 */           if (ticket != null && ticket.getAdditionalSubType() != null && ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MARKETPLACE) && 
/* 204 */             promo == null) {
/* 205 */             this.logger.debug("No se graba String 15:40:02 --> promo1 null");
/*     */           }
/*     */           
/* 208 */           itemTicket.getProratedPaymentPlan().add(promo);
/*     */         } 
/*     */       } 
/*     */     } 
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
/*     */ 
/*     */   
/*     */   private void consumeExternalPromoAmounts(TicketLiverpool ticket, PaymentTransaction payment, Integer gsaTender, String planId, Integer installment, String tlogDescriptor, String tlogMessageCRM3) {
/* 227 */     DecimalNumber paymentAmount = payment.getAmount();
/*     */     
/* 229 */     Iterator i = ticket.getActiveItems().iterator();
/*     */     
/* 231 */     while (i.hasNext() && paymentAmount.doubleValue() > 0.0D) {
/*     */       
/* 233 */       ItemTicketLiverpool itemTicket = i.next();
/*     */ 
/*     */       
/* 236 */       DecimalNumber residual = itemTicket.getExtendedPrice();
/*     */ 
/*     */       
/* 239 */       residual = residual.sub(itemTicket.getTotalProratedTotalDiscount().abs());
/*     */ 
/*     */       
/* 242 */       residual = residual.sub(itemTicket.getDiscountPromoTotal().abs());
/*     */ 
/*     */       
/* 245 */       residual = residual.sub(itemTicket.getTotalProratedPaymentPlan());
/*     */ 
/*     */       
/* 248 */       residual = residual.sub(itemTicket.getTotalProratedFirstDayPaymentPlan());
/*     */ 
/*     */       
/* 251 */       if (residual.doubleValue() > 0.0D) {
/*     */ 
/*     */         
/* 254 */         ProratedPromoPaymentPlan promo = new ProratedPromoPaymentPlan();
/* 255 */         promo.setGsaTender(gsaTender);
/* 256 */         promo.setInstallment(installment);
/* 257 */         promo.setPlanId(Integer.valueOf(planId));
/* 258 */         promo.setAmount(DecimalNumber.ZERO);
/* 259 */         promo.setTlogDescriptor(tlogDescriptor);
/* 260 */         promo.setTlogMessageCRM3(tlogMessageCRM3);
/* 261 */         if (payment.getAdditionalData("ad_promo_account") != null) {
/* 262 */           promo.setAccount((String)payment.getAdditionalData("ad_promo_account"));
/*     */         }
/*     */         
/* 265 */         DecimalNumber residualToApply = DecimalNumber.ZERO;
/*     */ 
/*     */ 
/*     */         
/* 269 */         if (paymentAmount.doubleValue() >= residual.doubleValue()) {
/* 270 */           residualToApply = residual;
/*     */         } else {
/* 272 */           residualToApply = paymentAmount;
/*     */         } 
/*     */         
/* 275 */         itemTicket.setTotalProratedPaymentPlan(itemTicket.getTotalProratedPaymentPlan().add(residualToApply));
/* 276 */         promo.setAmount(promo.getAmount().add(residualToApply));
/* 277 */         paymentAmount = paymentAmount.sub(residualToApply);
/* 278 */         if (ticket != null && ticket.getAdditionalSubType() != null && ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MARKETPLACE) && 
/* 279 */           promo == null) {
/* 280 */           this.logger.debug("No se graba String 15:40:02 --> promo2 null");
/*     */         }
/*     */         
/* 283 */         itemTicket.getProratedPaymentPlan().add(promo);
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   private void validateAppliedPlans(TicketLiverpool ticket, ProratedPromoPaymentPlan promo, ItemTicketLiverpool itemTicket) {
/*     */     try {
/* 290 */       if (ticket.getItemOriginalPlans() != null) {
/* 291 */         for (int j = 0; j < ticket.getItemOriginalPlans().size(); j++) {
/* 292 */           ItemOriginalPlans itemOriginalPlan = ticket.getItemOriginalPlans().get(j);
/* 293 */           if (itemOriginalPlan != null && itemTicket.getBarcode().equals(itemOriginalPlan.getItem()) && 
/* 294 */             itemTicket != null && promo != null && promo.getPlanId().equals(itemOriginalPlan.getPlanId()) && promo
/* 295 */             .getInstallment().equals(itemOriginalPlan.getInstallments())) {
/* 296 */             String[] tenders = itemOriginalPlan.getTender().split(",");
/* 297 */             for (int k = 0; k < tenders.length; k++) {
/* 298 */               if (tenders[k].equals(promo.getGsaTender().toString()) && 
/* 299 */                 itemOriginalPlan.getTlogMessage().length() > 0 && !promo.getTlogDescriptor().equals(itemOriginalPlan.getTlogMessage())) {
/* 300 */                 this.logger.debug("TlogMessage cambiado:" + itemTicket.getBarcode() + " - " + promo.getPlanId() + " - " + promo
/* 301 */                     .getInstallment() + " - " + promo.getTlogDescriptor() + " a " + itemOriginalPlan.getTlogMessage());
/* 302 */                 promo.setTlogDescriptor(itemOriginalPlan.getTlogMessage());
/*     */               }
/*     */             
/*     */             }
/*     */           
/*     */           } 
/*     */         } 
/*     */       }
/* 310 */     } catch (Exception e) {
/* 311 */       this.logger.error("Error validateAppliedPlans:" + e.getMessage(), e);
/*     */     } 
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
/*     */ 
/*     */   
/*     */   private void returnProratedPromoPaymentPlan(TicketLiverpool ticket, PaymentTransaction payment, Integer gsaTender, String planId, Integer installment, ITerminalDAO terminalDao, Context context, StoreLiverpoolOptions storeOptions) {
/* 328 */     String cardType = (String)payment.getAdditionalData("adCardPaymentCardType");
/* 329 */     if (ticket.getType().is(TransactionSubtype.RETURN) && 
/* 330 */       Util.isLiverpoolTerminal(context, terminalDao) && storeOptions
/* 331 */       .isStringSkuPlanMsisinTicket() && planId
/*     */       
/* 333 */       .equals("400") && ticket
/*     */       
/* 335 */       .getItems() != null && ticket.getItems().size() > 0 && (ticket
/* 336 */       .getCDPRefoundAvailable() == null || 
/* 337 */       !ticket.getCDPRefoundAvailable().booleanValue()) && 
/* 338 */       !cardType.equalsIgnoreCase("bancariaExterna") && 
/* 339 */       !cardType.equalsIgnoreCase("extranjera")) {
/*     */       
/* 341 */       Iterator it = ticket.getItems().iterator();
/*     */       
/* 343 */       while (it.hasNext()) {
/* 344 */         ItemTicketLiverpool itemTicket = it.next();
/* 345 */         ProratedPromoPaymentPlan proratedPromoPaymentPlan = new ProratedPromoPaymentPlan();
/* 346 */         proratedPromoPaymentPlan.setPlanId(new Integer(planId));
/* 347 */         proratedPromoPaymentPlan.setInstallment(installment);
/* 348 */         proratedPromoPaymentPlan.setGsaTender(gsaTender);
/* 349 */         proratedPromoPaymentPlan.setAmount(itemTicket.getExtendedPrice());
/* 350 */         itemTicket.getProratedPaymentPlan().add(proratedPromoPaymentPlan);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ConsumePromoAmountsRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */