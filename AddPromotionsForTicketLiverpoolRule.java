/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*     */ 
/*     */ import ar.com.retailsolutions.promo.client.IAttribute;
/*     */ import ar.com.retailsolutions.promo.client.IBenefit;
/*     */ import ar.com.retailsolutions.promo.client.IOption;
/*     */ import ar.com.retailsolutions.promo.client.IPromotion;
/*     */ import ar.com.retailsolutions.promo.client.IResponseLine;
/*     */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*     */ import com.synthesis.bridge.bcore.business.rules.promo.AddPromotionsForTicketRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.transactions.DiscountCalculationData;
/*     */ import com.synthesis.bridge.bcore.business.util.DiscountTaxesUtils;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.CouponIssuedTicket;
/*     */ import com.synthesis.bridge.bcore.entities.CouponRedeemTicket;
/*     */ import com.synthesis.bridge.bcore.entities.Discount;
/*     */ import com.synthesis.bridge.bcore.entities.PriceModifier;
/*     */ import com.synthesis.bridge.bcore.entities.PromotionPriceModifier;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PromotionPriceModifierLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.slf4j.Logger;
/*     */ import org.slf4j.LoggerFactory;
/*     */ 
/*     */ public class AddPromotionsForTicketLiverpoolRule
/*     */   extends AddPromotionsForTicketRule
/*     */ {
/*  38 */   static final Logger logger = LoggerFactory.getLogger(AddPromotionsForTicketLiverpoolRule.class);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public String doIt(Context context) {
/*  49 */     OperatorSession session = (OperatorSession)context.get("session");
/*  50 */     List tentativePromotions = (List)context.get("tentativePromotionsList");
/*     */     
/*  52 */     if (session.getSerializedTransaction().getTransaction() instanceof Ticket) {
/*  53 */       Ticket ticket = (Ticket)session.getSerializedTransaction().getTransaction();
/*  54 */       if (context != null) {
/*  55 */         boolean isSplitTrx = context.getBool("isSplitTrx", false);
/*  56 */         if (isSplitTrx) {
/*  57 */           ticket = (Ticket)context.get("transaction");
/*     */         }
/*     */       } 
/*     */       
/*  61 */       if (!ticket.getContigencyFlag().booleanValue()) {
/*  62 */         List promoOptions = session.getPromoOptions();
/*  63 */         if (promoOptions != null && promoOptions.size() > 0 && ticket.getPromoOptionSelected() != null) {
/*     */           
/*  65 */           Integer promoOptionSelected = ticket.getPromoOptionSelected();
/*  66 */           IOption promoOption = promoOptions.get(promoOptionSelected.intValue());
/*     */           
/*  68 */           List promotions = promoOption.getPromotions();
/*     */           
/*  70 */           Iterator i = promotions.iterator();
/*     */ 
/*     */           
/*  73 */           clearDiscounts(ticket);
/*  74 */           while (i.hasNext()) {
/*     */             
/*  76 */             IPromotion promotion = i.next();
/*  77 */             if (tentativePromotions == null || !tentativePromotions.contains(promotion.getId())) {
/*     */               
/*  79 */               if (tentativePromotions == null) {
/*  80 */                 logger.debug("No se procesó regla de tentativePromotions.");
/*     */               }
/*  82 */               processBenefits((Transaction)ticket, promotion, context);
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */       
/*  88 */       if (ticket instanceof TicketLiverpool) {
/*  89 */         TicketLiverpool ticketLiverpool = (TicketLiverpool)ticket;
/*  90 */         if (ticketLiverpool.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_TRADE_IN)) {
/*     */ 
/*     */           
/*  93 */           Iterator i = ticketLiverpool.getItemsWithoutAnnulled().iterator();
/*  94 */           while (i.hasNext()) {
/*  95 */             ItemTicketLiverpool itemTicketLiverpool = i.next();
/*  96 */             ItemLiverpool itemLiverpool = (ItemLiverpool)itemTicketLiverpool.getItem();
/*     */             
/*  98 */             if (itemLiverpool != null && itemLiverpool
/*  99 */               .isSkuCommodity() && ticketLiverpool
/* 100 */               .getTradeIn() != null) {
/*     */               
/* 102 */               PriceModifier priceModifier = new PriceModifier();
/* 103 */               priceModifier.setMethodCode("PM");
/* 104 */               priceModifier.setAction("SB");
/* 105 */               priceModifier.setType("AMT");
/* 106 */               priceModifier.setAmount(ticketLiverpool.getTradeIn().getAmount());
/* 107 */               priceModifier.setPromotionNumber(Messages.get("sale.trade.in.liverpool"));
/*     */               
/* 109 */               itemTicketLiverpool.addPriceModifier(priceModifier);
/*     */               break;
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 116 */     return null;
/*     */   }
/*     */   
/*     */   protected void processBenefits(Transaction transaction, IPromotion promotion, Context context) {
/* 120 */     List benefits = promotion.getBenefits();
/* 121 */     Iterator i = benefits.iterator();
/* 122 */     EvaluateCombos combos = new EvaluateCombos();
/* 123 */     while (i.hasNext()) {
/* 124 */       IBenefit benefit = i.next();
/* 125 */       String strBenefitType = benefit.getBenefitType();
/* 126 */       IAttribute attribute = null;
/*     */       try {
/* 128 */         attribute = benefit.getAttributeValueByName("percenttype");
/* 129 */       } catch (PromoClientException e1) {
/* 130 */         logger.debug(e1.getMessage());
/*     */       } 
/* 132 */       if (strBenefitType.equals("PercentageDiscount") || strBenefitType
/* 133 */         .equals("FixedDiscount") || strBenefitType
/* 134 */         .equals("NewPrice") || strBenefitType
/* 135 */         .equals("CouponFixedDiscount") || (strBenefitType
/* 136 */         .equals("TenderDiscountBenefit") && attribute != null && "discount"
/*     */         
/* 138 */         .equals(attribute.getValue()))) {
/*     */         
/* 140 */         List appliedLines = benefit.getAppliedLines();
/* 141 */         Iterator j = appliedLines.iterator();
/* 142 */         while (j.hasNext()) {
/* 143 */           IResponseLine responseLine = j.next();
/* 144 */           processResponseLine(responseLine, strBenefitType, transaction, benefit, promotion, context, combos);
/*     */         }  continue;
/* 146 */       }  if (strBenefitType.equals("CouponBenefit")) {
/* 147 */         addCouponBenefit(benefit, transaction, promotion.getNro()); continue;
/* 148 */       }  if (strBenefitType.equals("GiftBenefit")) {
/* 149 */         addGiftBenefit(benefit, transaction, promotion.getNro());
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void populatePriceModifier(IPromotion promotion, IBenefit benefit, String strBenefitType, DecimalNumber promoDiscount, PromotionPriceModifier priceModifier) throws PromoClientException {
/* 175 */     priceModifier.setMethodCode("PM");
/* 176 */     priceModifier.setReason("PM");
/*     */     
/* 178 */     priceModifier.setAmount(promoDiscount);
/*     */     
/* 180 */     IAttribute attribute = benefit.getAttributeValueByName("baseAmount");
/* 181 */     DecimalNumber previousPrice = new DecimalNumber(attribute.getValue());
/* 182 */     priceModifier.setPreviousPrice(previousPrice);
/*     */ 
/*     */     
/* 185 */     String tlogMessage = benefit.getAttributeValueByName("TLOGMessage").getValue();
/* 186 */     if (benefit.getAttributeValueByName("account") != null && benefit.getAttributeValueByName("account").getValue() != null) {
/* 187 */       priceModifier.setAccount(benefit.getAttributeValueByName("account").getValue());
/*     */     }
/* 189 */     priceModifier.setPromotionID(tlogMessage);
/* 190 */     priceModifier.setPromotionIDTemp(tlogMessage);
/* 191 */     priceModifier.setPromotionNumber(tlogMessage);
/* 192 */     priceModifier.setTlogMessage(tlogMessage);
/* 193 */     priceModifier.setDisplayMessage(benefit.getAttributeValueByName("displayMessage").getValue());
/* 194 */     priceModifier.setPrinterMessage(benefit.getAttributeValueByName("printerMessage").getValue());
/* 195 */     if (strBenefitType.equals("PercentageDiscount")) {
/*     */       
/* 197 */       attribute = benefit.getAttributeValueByName("discountPercentage");
/* 198 */       String percent = attribute.getValue();
/* 199 */       priceModifier.setPercent(new DecimalNumber(percent));
/* 200 */       priceModifier.setAction("SB");
/* 201 */       priceModifier.setType("PER");
/* 202 */     } else if (strBenefitType.equals("TenderDiscountBenefit")) {
/*     */       
/* 204 */       attribute = benefit.getAttributeValueByName("percent");
/* 205 */       String percent = attribute.getValue();
/* 206 */       priceModifier.setPercent(new DecimalNumber(percent));
/* 207 */       priceModifier.setAction("SB");
/* 208 */       priceModifier.setType("PER");
/* 209 */     } else if (strBenefitType.equals("FixedDiscount") || strBenefitType.equals("CouponFixedDiscount")) {
/*     */       
/* 211 */       priceModifier.setAction("SB");
/* 212 */       priceModifier.setType("AMT");
/*     */     } else {
/*     */       
/* 215 */       attribute = benefit.getAttributeValueByName("newPrice");
/* 216 */       DecimalNumber newPrice = new DecimalNumber(attribute.getValue());
/* 217 */       priceModifier.setNewPrice(newPrice);
/*     */     } 
/* 219 */     if (priceModifier instanceof PromotionPriceModifierLiverpool) {
/* 220 */       ((PromotionPriceModifierLiverpool)priceModifier).setConditionParticipants(promotion.getConditionParticipants());
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void clearDiscounts(Ticket ticket) {
/* 227 */     Iterator items = ticket.getItems().iterator();
/* 228 */     while (items.hasNext()) {
/* 229 */       ItemTicket itemTicket = items.next();
/* 230 */       itemTicket.setDiscountPromoTotal(DecimalNumber.ZERO);
/* 231 */       if (itemTicket.getDiscounts() != null && !itemTicket.getDiscounts().isEmpty()) {
/* 232 */         Iterator itDiscounts = itemTicket.getDiscounts().iterator();
/* 233 */         while (itDiscounts.hasNext()) {
/* 234 */           Discount discount = itDiscounts.next();
/* 235 */           if (discount.isPromo())
/* 236 */             itDiscounts.remove(); 
/*     */         } 
/*     */       } 
/* 239 */       if (itemTicket.getPriceModifiers() != null && !itemTicket.getPriceModifiers().isEmpty()) {
/* 240 */         Iterator itPriceModifier = itemTicket.getPriceModifiers().iterator();
/* 241 */         while (itPriceModifier.hasNext()) {
/* 242 */           PriceModifier priceModifier = itPriceModifier.next();
/* 243 */           if (priceModifier instanceof PromotionPriceModifier) {
/* 244 */             itPriceModifier.remove();
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected DecimalNumber getExtendedPrice(int sequence, Transaction transaction) {
/* 254 */     Ticket ticket = (Ticket)transaction;
/* 255 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/*     */     
/* 257 */     DecimalNumber extendedPrice = null;
/*     */     
/* 259 */     if (itemTicket != null) {
/* 260 */       extendedPrice = itemTicket.getOriginalExtendedPrice().add(itemTicket.getDiscountTotal());
/*     */     }
/*     */     
/* 263 */     return extendedPrice;
/*     */   }
/*     */ 
/*     */   
/*     */   protected void processResponseLine(IResponseLine responseLine, String strBenefitType, Transaction transaction, IBenefit benefit, IPromotion promotion, Context context, EvaluateCombos combos) {
/* 268 */     Ticket ticket = (Ticket)transaction;
/* 269 */     ItemTicket itemTicket = ticket.getItemTicket(responseLine.getSequence());
/*     */     
/* 271 */     if (itemTicket != null) {
/*     */       try {
/* 273 */         String tlogMessage = benefit.getAttributeValueByName("TLOGMessage").getValue();
/* 274 */         if (itemTicket.getItem() != null && itemTicket.getItem().getParent() != null && tlogMessage != null && 
/* 275 */           Util.isBenefitEmploye(tlogMessage, "label.list.promo", "CASA")) {
/*     */           return;
/*     */         }
/* 278 */       } catch (PromoClientException e) {
/* 279 */         logger.warn("No existe campo TLOGMessage " + e, (Throwable)e);
/*     */       } 
/*     */       
/* 282 */       String newPriceStr = null;
/*     */       try {
/* 284 */         if (strBenefitType.equals("NewPrice")) {
/* 285 */           newPriceStr = benefit.getAttributeValueByName("newPrice").getValue();
/* 286 */           DecimalNumber newPrice = new DecimalNumber(newPriceStr);
/* 287 */           if (itemTicket.getItem() != null && itemTicket.getItem().getPrice() != null && itemTicket
/* 288 */             .getItem().getPrice().less(newPrice)) {
/*     */             return;
/*     */           }
/*     */         } 
/* 292 */       } catch (Exception e) {
/* 293 */         logger.warn("No existe campo newPrice " + e, e);
/*     */       } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*     */       try {
/* 303 */         String discountAmountStr = benefit.getAttributeValueByName("unitDiscountAmount").getValue();
/* 304 */         DecimalNumber discountAmount = new DecimalNumber(discountAmountStr);
/* 305 */         if (itemTicket.getItem() != null && itemTicket.getItem().getPrice() != null && itemTicket
/* 306 */           .getItem().getPrice().less(discountAmount)) {
/*     */           return;
/*     */         }
/*     */       }
/* 310 */       catch (Exception e) {
/* 311 */         logger.error("No existe campo value " + e, e);
/*     */       } 
/*     */       
/* 314 */       int promoSequence = responseLine.getSequence();
/* 315 */       if (mustProrrateMonetaryBenefit(transaction, promoSequence, strBenefitType, context)) {
/*     */         
/* 317 */         prorrateResponseLine(responseLine, strBenefitType, transaction, benefit, promotion);
/*     */       }
/*     */       else {
/*     */         
/* 321 */         if (strBenefitType.equals("CouponFixedDiscount"))
/*     */         {
/* 323 */           setRedeemCouponBidirectionalAssociation(transaction, promotion, promoSequence);
/*     */         }
/*     */         try {
/* 326 */           String value = (String)responseLine.getAttributeValueByName("value");
/* 327 */           DecimalNumber promoDiscount = (new DecimalNumber(value)).newScale();
/*     */           try {
/* 329 */             if (strBenefitType != null && strBenefitType.equals("PercentageDiscount")) {
/*     */               
/* 331 */               IAttribute attribute = benefit.getAttributeValueByName("discountPercentage");
/* 332 */               String percent = attribute.getValue();
/* 333 */               if (Float.parseFloat(percent) >= 100.0F) {
/* 334 */                 DecimalNumber itemNetPrice = itemTicket.getExtendedPrice().div(itemTicket.getQuantity());
/*     */                 
/* 336 */                 if (EvaluateCombos.getNumCombos(promotion, context) > 1 && itemTicket.getQuantity().greater(DecimalNumber.ONE)) {
/* 337 */                   itemNetPrice = itemTicket.getOriginalExtendedPrice().div(itemTicket.getQuantity());
/*     */                 }
/* 339 */                 itemNetPrice = itemNetPrice.sub(itemTicket.getDiscountPromoTotal().div(itemTicket.getQuantity()).abs());
/* 340 */                 if (promoDiscount.greater(itemNetPrice)) {
/* 341 */                   promoDiscount = itemNetPrice;
/* 342 */                   if (promoDiscount.less(DecimalNumber.ZERO)) promoDiscount = DecimalNumber.ZERO; 
/*     */                 } 
/*     */               } 
/*     */             } 
/* 346 */           } catch (Exception e) {
/* 347 */             logger.error("Error promo combo:" + e, e);
/*     */           } 
/*     */           
/* 350 */           PromotionPriceModifierLiverpool priceModifier = new PromotionPriceModifierLiverpool();
/* 351 */           populatePriceModifier(promotion, benefit, strBenefitType, promoDiscount, (PromotionPriceModifier)priceModifier);
/*     */ 
/*     */ 
/*     */           
/* 355 */           Discount discount = new Discount();
/* 356 */           populateDiscount(transaction, promotion, benefit, strBenefitType, promoSequence, promoDiscount, discount);
/*     */ 
/*     */           
/* 359 */           discount.setPrinterMessage(benefit
/* 360 */               .getAttributeValueByName("printerMessage").getValue().toString());
/* 361 */           promoDiscount = promoDiscount.negate();
/* 362 */           DecimalNumber extendedPrice = getExtendedPrice(promoSequence, transaction);
/* 363 */           if (extendedPrice.less(DecimalNumber.ZERO)) {
/* 364 */             promoDiscount = promoDiscount.abs();
/*     */           }
/*     */           
/* 367 */           setExtendedPrice(extendedPrice.add(promoDiscount), promoSequence, transaction);
/* 368 */           addDiscount(discount, promoSequence, transaction);
/* 369 */           addPriceModifier((PromotionPriceModifier)priceModifier, promoSequence, transaction);
/*     */         }
/* 371 */         catch (PromoClientException e) {
/* 372 */           logger.error("PromoClientException:" + e, (Throwable)e);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void addDiscount(Discount discount, int sequence, Transaction transaction) {
/* 382 */     Ticket ticket = (Ticket)transaction;
/* 383 */     ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)ticket.getItemTicket(sequence);
/* 384 */     if (itemTicket != null && itemTicket.getPromoOptionSelected() == null) {
/* 385 */       itemTicket.addDiscount(discount);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void addGeneratorItem(CouponIssuedTicket coupon, int sequence, Transaction transaction) {
/* 393 */     Ticket ticket = (Ticket)transaction;
/* 394 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/* 395 */     if (itemTicket != null && ((ItemTicketLiverpool)itemTicket).getPromoOptionSelected() == null) {
/* 396 */       coupon.addGeneratorItem(itemTicket);
/* 397 */       itemTicket.addGeneratedCoupon(coupon);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void addPriceModifier(PromotionPriceModifier priceModifier, int sequence, Transaction transaction) {
/* 405 */     Ticket ticket = (Ticket)transaction;
/* 406 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/* 407 */     if (itemTicket != null && ((ItemTicketLiverpool)itemTicket).getPromoOptionSelected() == null) {
/* 408 */       itemTicket.addPriceModifier((PriceModifier)priceModifier);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void setExtendedPrice(DecimalNumber extendedPrice, int sequence, Transaction transaction) {
/* 416 */     Ticket ticket = (Ticket)transaction;
/* 417 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/* 418 */     if (itemTicket != null) {
/* 419 */       itemTicket.setExtendedPrice(extendedPrice);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected boolean isReturned(int promoSequence, Transaction transaction) {
/* 427 */     Ticket ticket = (Ticket)transaction;
/* 428 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/* 429 */     if (itemTicket != null) {
/* 430 */       return itemTicket.isReturned();
/*     */     }
/* 432 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected boolean isVoid(int promoSequence, Transaction transaction) {
/* 439 */     Ticket ticket = (Ticket)transaction;
/* 440 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/* 441 */     if (itemTicket != null) {
/* 442 */       return itemTicket.isVoiding();
/*     */     }
/* 444 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void processRedeemCoupon(int promoSequence, Transaction transaction) {
/* 451 */     Ticket ticket = (Ticket)transaction;
/* 452 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/* 453 */     if (itemTicket != null && ((ItemTicketLiverpool)itemTicket).getPromoOptionSelected() == null) {
/* 454 */       CouponRedeemTicket redeemCoupon = ticket.getRedeemCouponByPromoSequence(promoSequence);
/* 455 */       redeemCoupon.getCoupon().addAppliedItem(itemTicket);
/* 456 */       itemTicket.addAppliedCoupon(redeemCoupon);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected int getNumberOfDiscounts(int promoSequence, Transaction transaction) {
/* 464 */     Ticket ticket = (Ticket)transaction;
/* 465 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/*     */     try {
/* 467 */       if (itemTicket != null && itemTicket.getDiscounts() != null && itemTicket.getDiscounts().size() > 0) {
/* 468 */         return itemTicket.getDiscounts().size();
/*     */       }
/* 470 */     } catch (Exception e) {
/* 471 */       logger.error("", e);
/*     */     } 
/*     */     
/* 474 */     return 0;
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
/*     */   protected Discount createDiscount(ItemTicket itemTicket, DecimalNumber promoDiscount, DecimalNumber discountPercentage, DecimalNumber baseAmount, IPromotion promotion, IBenefit benefit, Transaction transaction) throws PromoClientException {
/* 491 */     Discount discount = new Discount();
/* 492 */     if (itemTicket != null && itemTicket.getItem() != null) {
/*     */       
/* 494 */       discount.setPromo(true);
/* 495 */       discount.setIndex(itemTicket.getDiscounts().size() + 1);
/* 496 */       discount.setDiscount(promoDiscount);
/* 497 */       discount.setSourceBenefit(benefit);
/*     */       
/* 499 */       discount.setPromotion(promotion);
/*     */ 
/*     */       
/* 502 */       DiscountCalculationData discountCalculationData = DiscountTaxesUtils.calculateDiscountTaxes(itemTicket, discount.getDiscount(), false);
/* 503 */       discount.setNetAmount(discountCalculationData.netValue);
/* 504 */       discount.setVatAmount(discountCalculationData.priceIvaAmount);
/* 505 */       discount.setTaxAmount(discountCalculationData.internalTaxes);
/* 506 */       discount.setGrossAmount(discountCalculationData.grossAmount);
/*     */       
/* 508 */       String strBenefitType = benefit.getBenefitType();
/* 509 */       discount.setBaseAmount(baseAmount);
/*     */       
/* 511 */       if (benefit.getBenefitType().equals("PercentageDiscount")) {
/* 512 */         discount.setType(2);
/* 513 */         discount.setPercent(discountPercentage);
/* 514 */       } else if (strBenefitType.equals("TenderDiscountBenefit")) {
/*     */         
/* 516 */         discount.setType(2);
/* 517 */         IAttribute attribute = benefit.getAttributeValueByName("percent");
/* 518 */         String discountPercentageStr = attribute.getValue();
/* 519 */         discount.setPercent(new DecimalNumber(discountPercentageStr));
/*     */       } else {
/* 521 */         discount.setType(1);
/* 522 */         discount.setPercent(discountPercentage);
/*     */       } 
/*     */     } 
/* 525 */     return discount;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddPromotionsForTicketLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */