/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*     */ import ar.com.retailsolutions.promo.client.IAttribute;
/*     */ import ar.com.retailsolutions.promo.client.IBenefit;
/*     */ import ar.com.retailsolutions.promo.client.IOption;
/*     */ import ar.com.retailsolutions.promo.client.IPromotion;
/*     */ import ar.com.retailsolutions.promo.client.IResponseLine;
/*     */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*     */ import com.synthesis.bridge.bcore.business.rules.transactions.DiscountCalculationData;
/*     */ import com.synthesis.bridge.bcore.business.util.DiscountTaxesUtils;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.CouponIssuedTicket;
/*     */ import com.synthesis.bridge.bcore.entities.CouponRedeemTicket;
/*     */ import com.synthesis.bridge.bcore.entities.Discount;
/*     */ import com.synthesis.bridge.bcore.entities.PriceModifier;
/*     */ import com.synthesis.bridge.bcore.entities.PromotionPriceModifier;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PromotionPriceModifierLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.slf4j.Logger;
/*     */ 
/*     */ public class AddPromotionSingleForItemTicketRule extends AddPromotionsForTicketRule {
/*  33 */   private static final Logger logger = LoggerFactory.getLogger(AddPromotionSingleForItemTicketRule.class);
/*     */   public String doIt(Context context) {
/*  35 */     OperatorSession session = (OperatorSession)context.get("session");
/*  36 */     List tentativePromotions = (List)context.get("tentativePromotionsList");
/*     */     
/*  38 */     if (session.getSerializedTransaction().getTransaction() instanceof Ticket) {
/*  39 */       Ticket ticket = (Ticket)session.getSerializedTransaction().getTransaction();
/*     */       
/*  41 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  42 */       if (!Util.isPaymentInASingleTransaction(context, terminalDao)) {
/*  43 */         return null;
/*     */       }
/*  45 */       if (context != null) {
/*  46 */         boolean isSplitTrx = context.getBool("isSplitTrx", false);
/*  47 */         if (isSplitTrx) {
/*  48 */           ticket = (Ticket)context.get("transaction");
/*     */         }
/*     */       } 
/*     */       
/*  52 */       if (!ticket.getContigencyFlag().booleanValue() && 
/*  53 */         ticket.getNotAnnulledItems() != null && !ticket.getNotAnnulledItems().isEmpty()) {
/*  54 */         List items = ticket.getNotAnnulledItems();
/*  55 */         Iterator it = items.iterator();
/*     */         
/*  57 */         while (it.hasNext()) {
/*  58 */           ItemTicketLiverpool itemTicketLiverpool = it.next();
/*  59 */           if (itemTicketLiverpool.getPromoOptionSelected() != null && itemTicketLiverpool.getPromoOptions() != null && 
/*  60 */             !itemTicketLiverpool.getPromoOptions().isEmpty()) {
/*     */             
/*  62 */             List promoOptionsTicket = itemTicketLiverpool.getPromoOptions();
/*  63 */             for (int j = 0; j < promoOptionsTicket.size(); j++) {
/*  64 */               String op = String.valueOf(promoOptionsTicket.get(j));
/*  65 */               if (op != null && StringUtils.isNumeric(op)) {
/*  66 */                 int promoOptionSingle = Integer.parseInt(op);
/*  67 */                 List promoOptions = session.getPromoOptions();
/*  68 */                 if (promoOptions != null && promoOptionSingle < promoOptions.size() && promoOptionSingle >= 0) {
/*  69 */                   IOption promoOption = promoOptions.get(promoOptionSingle);
/*  70 */                   List promotions = promoOption.getPromotions();
/*     */                   
/*  72 */                   Iterator i = promotions.iterator();
/*     */ 
/*     */ 
/*     */                   
/*  76 */                   while (i.hasNext()) {
/*     */                     
/*  78 */                     IPromotion promotion = i.next();
/*  79 */                     if (tentativePromotions == null || !tentativePromotions.contains(promotion.getId())) {
/*     */                       
/*  81 */                       if (tentativePromotions == null) {
/*  82 */                         logger.debug("No se procesó regla de tentativePromotions.");
/*     */                       }
/*  84 */                       processBenefits((Transaction)ticket, promotion, context, itemTicketLiverpool);
/*     */                     } 
/*     */                   } 
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/*  97 */     return null;
/*     */   }
/*     */   
/*     */   private List getPromoOptions(List promoOptionsTicket) {
/* 101 */     List newList = new ArrayList();
/* 102 */     int matches = 0;
/* 103 */     for (int i = 0; i < promoOptionsTicket.size(); i++) {
/* 104 */       String idPromoI = promoOptionsTicket.get(i);
/* 105 */       for (int j = 0; j < promoOptionsTicket.size(); j++) {
/* 106 */         String idPromoJ = promoOptionsTicket.get(i);
/* 107 */         if (idPromoI.equals(idPromoJ)) {
/* 108 */           matches++;
/*     */         }
/*     */       } 
/* 111 */       if (matches == promoOptionsTicket.size()) {
/* 112 */         newList.add(idPromoI);
/*     */         break;
/*     */       } 
/*     */     } 
/* 116 */     return newList;
/*     */   }
/*     */   
/*     */   protected void processBenefits(Transaction transaction, IPromotion promotion, Context context, ItemTicketLiverpool itemTicket) {
/* 120 */     int itemPromoSequence = itemTicket.getPromoSequence();
/* 121 */     List benefits = promotion.getBenefits();
/* 122 */     Iterator i = benefits.iterator();
/* 123 */     EvaluateCombos combos = new EvaluateCombos();
/* 124 */     while (i.hasNext()) {
/* 125 */       IBenefit benefit = i.next();
/* 126 */       String strBenefitType = benefit.getBenefitType();
/* 127 */       IAttribute attribute = null;
/*     */       try {
/* 129 */         attribute = benefit.getAttributeValueByName("percenttype");
/* 130 */       } catch (PromoClientException e1) {
/* 131 */         logger.error(e1.getMessage());
/*     */       } 
/* 133 */       if (strBenefitType.equals("PercentageDiscount") || strBenefitType
/* 134 */         .equals("FixedDiscount") || strBenefitType
/* 135 */         .equals("NewPrice") || strBenefitType
/* 136 */         .equals("CouponFixedDiscount") || (strBenefitType
/* 137 */         .equals("TenderDiscountBenefit") && attribute != null && "discount"
/*     */         
/* 139 */         .equals(attribute.getValue()))) {
/*     */         
/* 141 */         List appliedLines = benefit.getAppliedLines();
/* 142 */         Iterator j = appliedLines.iterator();
/* 143 */         while (j.hasNext()) {
/* 144 */           IResponseLine responseLine = j.next();
/* 145 */           if (responseLine.getSequence() == itemPromoSequence)
/* 146 */             processResponseLine(responseLine, strBenefitType, transaction, benefit, promotion, context, combos); 
/*     */         }  continue;
/*     */       } 
/* 149 */       if (strBenefitType.equals("CouponBenefit")) {
/* 150 */         addCouponBenefit(benefit, transaction, promotion.getNro(), itemPromoSequence); continue;
/* 151 */       }  if (strBenefitType.equals("GiftBenefit")) {
/* 152 */         addGiftBenefit(benefit, transaction, promotion.getNro());
/*     */       }
/*     */     } 
/*     */   }
/*     */   
/*     */   public void addCouponBenefit(IBenefit benefit, Transaction transaction, String promotionNumber, int itemPromoSequence) {
/* 158 */     CouponIssuedTicket coupon = new CouponIssuedTicket();
/*     */     try {
/* 160 */       coupon.setBaseAmount(benefit.getAttributeValueByName("baseAmount").getValue());
/* 161 */       coupon.setCouponId(benefit.getAttributeValueByName("couponId").getValue());
/* 162 */       coupon.setQty(benefit.getAttributeValueByName("qty").getValue());
/* 163 */       coupon.setTlogMessage(benefit.getAttributeValueByName("TLOGMessage").getValue());
/* 164 */       coupon.setDisplayMessage(benefit.getAttributeValueByName("displayMessage").getValue());
/* 165 */       coupon.setPrinterMessage(benefit.getAttributeValueByName("printerMessage").getValue());
/*     */ 
/*     */       
/* 168 */       DecimalNumber couponAmount = getCouponAmount(coupon.getBaseAmount(), coupon.getQty());
/* 169 */       if (couponAmount != null) {
/* 170 */         coupon.setAmount(couponAmount);
/*     */       }
/*     */ 
/*     */       
/*     */       try {
/* 175 */         coupon.setValidity(benefit.getAttributeValueByName("validity").getValue());
/* 176 */       } catch (Exception exception) {}
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 181 */       List appliedLines = benefit.getAppliedLines();
/*     */ 
/*     */ 
/*     */       
/* 185 */       Iterator j = appliedLines.iterator();
/* 186 */       while (j.hasNext()) {
/* 187 */         IResponseLine responseLine = j.next();
/* 188 */         if (responseLine.getSequence() == itemPromoSequence) {
/* 189 */           addGeneratorItem(coupon, responseLine.getSequence(), transaction);
/*     */         }
/*     */       } 
/*     */       
/* 193 */       coupon.setPromotionNumber(promotionNumber);
/* 194 */       coupon.setBenefitNumber(benefit.getAttributeValueByName("nro").getValue());
/*     */ 
/*     */       
/* 197 */       addIssuedCoupon(coupon, transaction);
/*     */     }
/* 199 */     catch (PromoClientException promoClientException) {}
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private DecimalNumber getCouponAmount(String baseAmountStr, String qtyStr) {
/* 206 */     double amount = 0.0D;
/* 207 */     if (baseAmountStr != null && qtyStr != null) {
/* 208 */       double baseAmount = Double.valueOf(baseAmountStr).doubleValue();
/* 209 */       double qty = Double.valueOf(qtyStr).doubleValue();
/* 210 */       amount = baseAmount * qty / 100.0D;
/*     */     } 
/* 212 */     return new DecimalNumber(amount);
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
/*     */   protected void populatePriceModifier(IPromotion promotion, IBenefit benefit, String strBenefitType, DecimalNumber promoDiscount, PromotionPriceModifier priceModifier) throws PromoClientException {
/* 235 */     priceModifier.setMethodCode("PM");
/* 236 */     priceModifier.setReason("PM");
/*     */     
/* 238 */     priceModifier.setAmount(promoDiscount);
/*     */     
/* 240 */     IAttribute attribute = benefit.getAttributeValueByName("baseAmount");
/* 241 */     DecimalNumber previousPrice = new DecimalNumber(attribute.getValue());
/* 242 */     priceModifier.setPreviousPrice(previousPrice);
/*     */ 
/*     */     
/* 245 */     String tlogMessage = benefit.getAttributeValueByName("TLOGMessage").getValue();
/* 246 */     if (benefit.getAttributeValueByName("account") != null && benefit.getAttributeValueByName("account").getValue() != null) {
/* 247 */       priceModifier.setAccount(benefit.getAttributeValueByName("account").getValue());
/*     */     }
/* 249 */     priceModifier.setPromotionID(tlogMessage);
/* 250 */     priceModifier.setPromotionIDTemp(tlogMessage);
/* 251 */     priceModifier.setPromotionNumber(tlogMessage);
/* 252 */     priceModifier.setTlogMessage(tlogMessage);
/* 253 */     priceModifier.setDisplayMessage(benefit.getAttributeValueByName("displayMessage").getValue());
/* 254 */     priceModifier.setPrinterMessage(benefit.getAttributeValueByName("printerMessage").getValue());
/* 255 */     if (strBenefitType.equals("PercentageDiscount")) {
/*     */       
/* 257 */       attribute = benefit.getAttributeValueByName("discountPercentage");
/* 258 */       String percent = attribute.getValue();
/* 259 */       priceModifier.setPercent(new DecimalNumber(percent));
/* 260 */       priceModifier.setAction("SB");
/* 261 */       priceModifier.setType("PER");
/* 262 */     } else if (strBenefitType.equals("TenderDiscountBenefit")) {
/*     */       
/* 264 */       attribute = benefit.getAttributeValueByName("percent");
/* 265 */       String percent = attribute.getValue();
/* 266 */       priceModifier.setPercent(new DecimalNumber(percent));
/* 267 */       priceModifier.setAction("SB");
/* 268 */       priceModifier.setType("PER");
/* 269 */     } else if (strBenefitType.equals("FixedDiscount") || strBenefitType.equals("CouponFixedDiscount")) {
/*     */       
/* 271 */       priceModifier.setAction("SB");
/* 272 */       priceModifier.setType("AMT");
/*     */     } else {
/*     */       
/* 275 */       attribute = benefit.getAttributeValueByName("newPrice");
/* 276 */       DecimalNumber newPrice = new DecimalNumber(attribute.getValue());
/* 277 */       priceModifier.setNewPrice(newPrice);
/*     */     } 
/* 279 */     if (priceModifier instanceof PromotionPriceModifierLiverpool) {
/* 280 */       ((PromotionPriceModifierLiverpool)priceModifier).setConditionParticipants(promotion.getConditionParticipants());
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void clearDiscounts(Ticket ticket) {
/* 287 */     Iterator items = ticket.getItems().iterator();
/* 288 */     while (items.hasNext()) {
/* 289 */       ItemTicket itemTicket = items.next();
/* 290 */       itemTicket.setDiscountPromoTotal(DecimalNumber.ZERO);
/* 291 */       if (itemTicket.getDiscounts() != null && !itemTicket.getDiscounts().isEmpty()) {
/* 292 */         Iterator itDiscounts = itemTicket.getDiscounts().iterator();
/* 293 */         while (itDiscounts.hasNext()) {
/* 294 */           Discount discount = itDiscounts.next();
/* 295 */           if (discount.isPromo())
/* 296 */             itDiscounts.remove(); 
/*     */         } 
/*     */       } 
/* 299 */       if (itemTicket.getPriceModifiers() != null && !itemTicket.getPriceModifiers().isEmpty()) {
/* 300 */         Iterator itPriceModifier = itemTicket.getPriceModifiers().iterator();
/* 301 */         while (itPriceModifier.hasNext()) {
/* 302 */           PriceModifier priceModifier = itPriceModifier.next();
/* 303 */           if (priceModifier instanceof PromotionPriceModifier) {
/* 304 */             itPriceModifier.remove();
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   protected DecimalNumber getExtendedPrice(int sequence, Transaction transaction) {
/* 314 */     Ticket ticket = (Ticket)transaction;
/* 315 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/*     */     
/* 317 */     DecimalNumber extendedPrice = null;
/*     */     
/* 319 */     if (itemTicket != null) {
/* 320 */       extendedPrice = itemTicket.getOriginalExtendedPrice().add(itemTicket.getDiscountTotal());
/*     */     }
/*     */     
/* 323 */     return extendedPrice;
/*     */   }
/*     */ 
/*     */   
/*     */   protected void processResponseLine(IResponseLine responseLine, String strBenefitType, Transaction transaction, IBenefit benefit, IPromotion promotion, Context context, EvaluateCombos combos) {
/* 328 */     Ticket ticket = (Ticket)transaction;
/* 329 */     ItemTicket itemTicket = ticket.getItemTicket(responseLine.getSequence());
/*     */     
/* 331 */     if (itemTicket != null) {
/*     */       try {
/* 333 */         String tlogMessage = benefit.getAttributeValueByName("TLOGMessage").getValue();
/* 334 */         if (itemTicket.getItem() != null && itemTicket.getItem().getParent() != null && tlogMessage != null && 
/* 335 */           Util.isBenefitEmploye(tlogMessage, "label.list.promo", "CASA")) {
/*     */           return;
/*     */         }
/* 338 */       } catch (PromoClientException e) {
/* 339 */         logger.warn("No existe campo TLOGMessage " + e, (Throwable)e);
/*     */       } 
/*     */       
/* 342 */       String newPriceStr = null;
/*     */       try {
/* 344 */         if (strBenefitType.equals("NewPrice")) {
/* 345 */           newPriceStr = benefit.getAttributeValueByName("newPrice").getValue();
/* 346 */           DecimalNumber newPrice = new DecimalNumber(newPriceStr);
/* 347 */           if (itemTicket.getItem() != null && itemTicket.getItem().getPrice() != null && itemTicket
/* 348 */             .getItem().getPrice().less(newPrice)) {
/*     */             return;
/*     */           }
/*     */         } 
/* 352 */       } catch (Exception e) {
/* 353 */         logger.warn("No existe campo newPrice " + e, e);
/*     */       } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*     */       try {
/* 363 */         String discountAmountStr = benefit.getAttributeValueByName("unitDiscountAmount").getValue();
/* 364 */         DecimalNumber discountAmount = new DecimalNumber(discountAmountStr);
/* 365 */         if (itemTicket.getItem() != null && itemTicket.getItem().getPrice() != null && itemTicket
/* 366 */           .getItem().getPrice().less(discountAmount)) {
/*     */           return;
/*     */         }
/*     */       }
/* 370 */       catch (Exception e) {
/* 371 */         logger.warn("No existe campo value " + e, e);
/*     */       } 
/*     */       
/* 374 */       int promoSequence = responseLine.getSequence();
/* 375 */       if (mustProrrateMonetaryBenefit(transaction, promoSequence, strBenefitType, context)) {
/*     */         
/* 377 */         prorrateResponseLine(responseLine, strBenefitType, transaction, benefit, promotion);
/*     */       }
/*     */       else {
/*     */         
/* 381 */         if (strBenefitType.equals("CouponFixedDiscount"))
/*     */         {
/* 383 */           setRedeemCouponBidirectionalAssociation(transaction, promotion, promoSequence);
/*     */         }
/*     */         try {
/* 386 */           String value = (String)responseLine.getAttributeValueByName("value");
/* 387 */           DecimalNumber promoDiscount = (new DecimalNumber(value)).newScale();
/*     */           try {
/* 389 */             if (strBenefitType != null && strBenefitType.equals("PercentageDiscount")) {
/*     */               
/* 391 */               IAttribute attribute = benefit.getAttributeValueByName("discountPercentage");
/* 392 */               String percent = attribute.getValue();
/* 393 */               if (Float.parseFloat(percent) >= 100.0F) {
/* 394 */                 DecimalNumber itemNetPrice = itemTicket.getExtendedPrice().div(itemTicket.getQuantity());
/*     */                 
/* 396 */                 if (EvaluateCombos.getNumCombos(promotion, context) > 1 && itemTicket.getQuantity().greater(DecimalNumber.ONE)) {
/* 397 */                   itemNetPrice = itemTicket.getOriginalExtendedPrice().div(itemTicket.getQuantity());
/*     */                 }
/* 399 */                 itemNetPrice = itemNetPrice.sub(itemTicket.getDiscountPromoTotal().div(itemTicket.getQuantity()).abs());
/* 400 */                 if (promoDiscount.greater(itemNetPrice)) {
/* 401 */                   promoDiscount = itemNetPrice;
/* 402 */                   if (promoDiscount.less(DecimalNumber.ZERO)) promoDiscount = DecimalNumber.ZERO; 
/*     */                 } 
/*     */               } 
/*     */             } 
/* 406 */           } catch (Exception e) {
/* 407 */             logger.error("Error promo combo:" + e, e);
/*     */           } 
/*     */           
/* 410 */           PromotionPriceModifierLiverpool priceModifier = new PromotionPriceModifierLiverpool();
/* 411 */           populatePriceModifier(promotion, benefit, strBenefitType, promoDiscount, (PromotionPriceModifier)priceModifier);
/*     */ 
/*     */ 
/*     */           
/* 415 */           Discount discount = new Discount();
/* 416 */           populateDiscount(transaction, promotion, benefit, strBenefitType, promoSequence, promoDiscount, discount);
/*     */ 
/*     */           
/* 419 */           discount.setPrinterMessage(benefit
/* 420 */               .getAttributeValueByName("printerMessage").getValue().toString());
/* 421 */           promoDiscount = promoDiscount.negate();
/* 422 */           DecimalNumber extendedPrice = getExtendedPrice(promoSequence, transaction);
/* 423 */           if (extendedPrice.less(DecimalNumber.ZERO)) {
/* 424 */             promoDiscount = promoDiscount.abs();
/*     */           }
/*     */           
/* 427 */           setExtendedPrice(extendedPrice.add(promoDiscount), promoSequence, transaction);
/* 428 */           addDiscount(discount, promoSequence, transaction);
/* 429 */           addPriceModifier((PromotionPriceModifier)priceModifier, promoSequence, transaction);
/*     */         }
/* 431 */         catch (PromoClientException e) {
/* 432 */           logger.error("PromoClientException:" + e, (Throwable)e);
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void addDiscount(Discount discount, int sequence, Transaction transaction) {
/* 442 */     Ticket ticket = (Ticket)transaction;
/* 443 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/* 444 */     if (itemTicket != null) {
/* 445 */       itemTicket.addDiscount(discount);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void addGeneratorItem(CouponIssuedTicket coupon, int sequence, Transaction transaction) {
/* 453 */     Ticket ticket = (Ticket)transaction;
/* 454 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/* 455 */     if (itemTicket != null) {
/* 456 */       coupon.addGeneratorItem(itemTicket);
/* 457 */       itemTicket.addGeneratedCoupon(coupon);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void addPriceModifier(PromotionPriceModifier priceModifier, int sequence, Transaction transaction) {
/* 465 */     Ticket ticket = (Ticket)transaction;
/* 466 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/* 467 */     if (itemTicket != null) {
/* 468 */       itemTicket.addPriceModifier((PriceModifier)priceModifier);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void setExtendedPrice(DecimalNumber extendedPrice, int sequence, Transaction transaction) {
/* 476 */     Ticket ticket = (Ticket)transaction;
/* 477 */     ItemTicket itemTicket = ticket.getItemTicket(sequence);
/* 478 */     if (itemTicket != null) {
/* 479 */       itemTicket.setExtendedPrice(extendedPrice);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected boolean isReturned(int promoSequence, Transaction transaction) {
/* 487 */     Ticket ticket = (Ticket)transaction;
/* 488 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/* 489 */     if (itemTicket != null) {
/* 490 */       return itemTicket.isReturned();
/*     */     }
/* 492 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected boolean isVoid(int promoSequence, Transaction transaction) {
/* 499 */     Ticket ticket = (Ticket)transaction;
/* 500 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/* 501 */     if (itemTicket != null) {
/* 502 */       return itemTicket.isVoiding();
/*     */     }
/* 504 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected void processRedeemCoupon(int promoSequence, Transaction transaction) {
/* 511 */     Ticket ticket = (Ticket)transaction;
/* 512 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/* 513 */     if (itemTicket != null) {
/* 514 */       CouponRedeemTicket redeemCoupon = ticket.getRedeemCouponByPromoSequence(promoSequence);
/* 515 */       redeemCoupon.getCoupon().addAppliedItem(itemTicket);
/* 516 */       itemTicket.addAppliedCoupon(redeemCoupon);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected int getNumberOfDiscounts(int promoSequence, Transaction transaction) {
/* 524 */     Ticket ticket = (Ticket)transaction;
/* 525 */     ItemTicket itemTicket = ticket.getItemTicket(promoSequence);
/*     */     try {
/* 527 */       if (itemTicket != null && itemTicket.getDiscounts() != null && itemTicket.getDiscounts().size() > 0) {
/* 528 */         return itemTicket.getDiscounts().size();
/*     */       }
/* 530 */     } catch (Exception e) {
/* 531 */       logger.error("", e);
/*     */     } 
/*     */     
/* 534 */     return 0;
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
/* 551 */     Discount discount = new Discount();
/* 552 */     if (itemTicket != null && itemTicket.getItem() != null) {
/*     */       
/* 554 */       discount.setPromo(true);
/* 555 */       discount.setIndex(itemTicket.getDiscounts().size() + 1);
/* 556 */       discount.setDiscount(promoDiscount);
/* 557 */       discount.setSourceBenefit(benefit);
/*     */       
/* 559 */       discount.setPromotion(promotion);
/*     */ 
/*     */       
/* 562 */       DiscountCalculationData discountCalculationData = DiscountTaxesUtils.calculateDiscountTaxes(itemTicket, discount.getDiscount(), false);
/* 563 */       discount.setNetAmount(discountCalculationData.netValue);
/* 564 */       discount.setVatAmount(discountCalculationData.priceIvaAmount);
/* 565 */       discount.setTaxAmount(discountCalculationData.internalTaxes);
/* 566 */       discount.setGrossAmount(discountCalculationData.grossAmount);
/*     */       
/* 568 */       String strBenefitType = benefit.getBenefitType();
/* 569 */       discount.setBaseAmount(baseAmount);
/*     */       
/* 571 */       if (benefit.getBenefitType().equals("PercentageDiscount")) {
/* 572 */         discount.setType(2);
/* 573 */         discount.setPercent(discountPercentage);
/* 574 */       } else if (strBenefitType.equals("TenderDiscountBenefit")) {
/*     */         
/* 576 */         discount.setType(2);
/* 577 */         IAttribute attribute = benefit.getAttributeValueByName("percent");
/* 578 */         String discountPercentageStr = attribute.getValue();
/* 579 */         discount.setPercent(new DecimalNumber(discountPercentageStr));
/*     */       } else {
/* 581 */         discount.setType(1);
/* 582 */         discount.setPercent(discountPercentage);
/*     */       } 
/*     */     } 
/* 585 */     return discount;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddPromotionSingleForItemTicketRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */