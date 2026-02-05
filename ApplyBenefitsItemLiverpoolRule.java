/*      */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*      */ import ar.com.retailsolutions.promo.client.IAttribute;
/*      */ import ar.com.retailsolutions.promo.client.IBenefit;
/*      */ import ar.com.retailsolutions.promo.client.IOption;
/*      */ import ar.com.retailsolutions.promo.client.IPromotion;
/*      */ import ar.com.retailsolutions.promo.client.IResponseLine;
/*      */ import ar.com.retailsolutions.promo.client.util.AttributeException;
/*      */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*      */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*      */ import com.synthesis.bridge.bcore.business.rules.transactions.DiscountCalculationData;
/*      */ import com.synthesis.bridge.bcore.core.Context;
/*      */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*      */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*      */ import com.synthesis.bridge.bcore.entities.transactions.Ticket;
/*      */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.representations.promo.PromotionInfo;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.representations.promo.ValidatorPromo;
/*      */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.ItemsExtend;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponDilisa;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponInternet;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponItem;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponLoyalty;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponSiebel;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.business.TipoCrm;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PaymentPlanBenefitDataLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.promo.PaymentPlanProcessedLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.promo.SuggestedParticipants;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.ItemBenefitLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.util.PromoUtilLiverpool;
/*      */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*      */ import java.util.ArrayList;
/*      */ import java.util.Calendar;
/*      */ import java.util.Collection;
/*      */ import java.util.HashMap;
/*      */ import java.util.Iterator;
/*      */ import java.util.List;
/*      */ import java.util.Map;
/*      */ import org.slf4j.LoggerFactory;
/*      */ 
/*      */ public class ApplyBenefitsItemLiverpoolRule extends ApplyBenefitsRule {
/*   48 */   private static final Logger logger = LoggerFactory.getLogger(ApplyBenefitsItemLiverpoolRule.class);
/*      */   
/*      */   public String doIt(Context context) {
/*   51 */     (new ContextAssertions(context)).mandatory("session", OperatorSession.class)
/*   52 */       .mandatory("transaction", Ticket.class)
/*   53 */       .optional("storeOptions", StoreLiverpoolOptions.class)
/*   54 */       .optional("tentativePromotionsList", List.class);
/*      */     
/*   56 */     OperatorSession session = (OperatorSession)context.get("session");
/*   57 */     Map paymentPlansTicket = new HashMap();
/*      */     
/*   59 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*      */     
/*   61 */     List tentativePromotions = (List)context.get("tentativePromotionsList");
/*      */ 
/*      */     
/*   64 */     List promoOptions = session.getPromoOptions();
/*      */     
/*   66 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*   67 */     if (!Util.isPaymentInASingleTransaction(context, terminalDao)) {
/*   68 */       return null;
/*      */     }
/*   70 */     if (promoOptions != null && promoOptions.size() > 0) {
/*      */ 
/*      */       
/*   73 */       if (tentativePromotions == null || tentativePromotions.size() == 0) {
/*   74 */         context.put("amountTentativeBenefit", DecimalNumber.ZERO);
/*      */       }
/*      */       
/*   77 */       findPromo(promoOptions, ticket.getItemsWithoutAnnulled());
/*      */       
/*   79 */       applyBenefitSingle(ticket, tentativePromotions, context, promoOptions, paymentPlansTicket);
/*      */     } 
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*   85 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*   86 */     List paymentPlans = processPaymentPlansSale(ticket, storeOptions, context, paymentPlansTicket);
/*   87 */     ticket.getPromoPaymentPlans().addAll(paymentPlans);
/*      */     
/*   89 */     return null;
/*      */   }
/*      */   
/*      */   private void findPromo(List promoOptions, List itemsWithoutAnnulled) {
/*   93 */     if (itemsWithoutAnnulled != null && !itemsWithoutAnnulled.isEmpty()) {
/*   94 */       Iterator items = itemsWithoutAnnulled.iterator();
/*      */       
/*   96 */       while (items.hasNext()) {
/*   97 */         ItemTicketLiverpool itemLiverpool = items.next();
/*      */         
/*   99 */         if (itemLiverpool.getPromoOptionSelected() != null) {
/*      */           
/*  101 */           itemLiverpool.setPromoOptions(new ArrayList());
/*      */           
/*  103 */           Map promosSingleMap = itemLiverpool.getPromoOptionSelected();
/*      */           
/*  105 */           Iterator itSingleMap = promosSingleMap.keySet().iterator();
/*  106 */           while (itSingleMap.hasNext()) {
/*      */             
/*  108 */             String clave = String.valueOf(itSingleMap.next());
/*  109 */             if (promosSingleMap.containsKey(clave) && promosSingleMap.get(clave) != null) {
/*      */               
/*  111 */               PromotionInfo promotionInfo = (PromotionInfo)promosSingleMap.get(clave);
/*      */ 
/*      */               
/*  114 */               List promosId = promotionInfo.getPromotionIndicator();
/*      */ 
/*      */               
/*  117 */               int expectedMatches = promosId.size();
/*  118 */               int matches = 0;
/*      */ 
/*      */               
/*  121 */               for (int j = 0; j < promoOptions.size(); j++) {
/*      */                 
/*  123 */                 IOption option = promoOptions.get(j);
/*      */ 
/*      */                 
/*  126 */                 matches = findIdPromo(promosId, option);
/*      */ 
/*      */ 
/*      */                 
/*  130 */                 if (matches == expectedMatches) {
/*  131 */                   itemLiverpool.getPromoOptions().add(String.valueOf(j));
/*      */                   break;
/*      */                 } 
/*      */               } 
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     } 
/*      */   }
/*      */   
/*      */   private int findIdPromo(List promosSelected, IOption option) {
/*  143 */     int match = 0;
/*      */     
/*  145 */     Iterator itPromosSelected = promosSelected.iterator();
/*      */     
/*  147 */     while (itPromosSelected.hasNext()) {
/*  148 */       ValidatorPromo validator = itPromosSelected.next();
/*  149 */       String idPromoFind = validator.getIdPromo();
/*  150 */       String itemSeqFind = validator.getItemSeq();
/*      */       
/*  152 */       Iterator itOption = option.getPromotions().iterator();
/*  153 */       while (itOption.hasNext()) {
/*  154 */         IPromotion iPromotion = itOption.next();
/*      */         
/*  156 */         if (iPromotion.getId().equals(idPromoFind) || idPromoFind.endsWith(iPromotion.getId())) {
/*      */           
/*  158 */           List benefits = iPromotion.getBenefits();
/*  159 */           Iterator i = benefits.iterator();
/*  160 */           int controlador = 0;
/*  161 */           while (i.hasNext()) {
/*  162 */             IBenefit benefit = i.next();
/*  163 */             List appliedLines = benefit.getAppliedLines();
/*  164 */             if (appliedLines != null && appliedLines.size() > 0) {
/*  165 */               Iterator it = appliedLines.iterator();
/*  166 */               IResponseLine line = null;
/*  167 */               while (it.hasNext()) {
/*  168 */                 line = it.next();
/*  169 */                 String sequence = String.valueOf(line.getSequence());
/*      */                 
/*  171 */                 if (itemSeqFind.indexOf(sequence) >= 0) {
/*  172 */                   match++;
/*  173 */                   controlador++;
/*      */                   
/*      */                   break;
/*      */                 } 
/*      */               } 
/*      */             } 
/*  179 */             if (controlador > 0) {
/*      */               break;
/*      */             }
/*      */           } 
/*      */ 
/*      */           
/*  185 */           if (controlador > 0) {
/*      */             break;
/*      */           }
/*      */         } 
/*      */       } 
/*      */     } 
/*  191 */     return match;
/*      */   }
/*      */ 
/*      */   
/*      */   private void applyBenefitSingle(TicketLiverpool ticket, List tentativePromotions, Context context, List promoOptions, Map paymentPlansTicket) {
/*  196 */     List items = ticket.getItemsWithoutAnnulled();
/*  197 */     Iterator itemIt = items.iterator();
/*  198 */     while (itemIt.hasNext()) {
/*  199 */       ItemTicketLiverpool itemTicketLiverpool = itemIt.next();
/*  200 */       if (itemTicketLiverpool.getPromoOptionSelected() != null) {
/*  201 */         List promoIndex = itemTicketLiverpool.getPromoOptions();
/*  202 */         for (int i = 0; i < promoIndex.size(); i++) {
/*  203 */           String op = promoIndex.get(i);
/*  204 */           int opPromo = Integer.parseInt(op);
/*  205 */           if (opPromo < promoOptions.size()) {
/*  206 */             IOption promoOption = promoOptions.get(opPromo);
/*  207 */             applyBenefits(ticket, promoOption, tentativePromotions, context, paymentPlansTicket, itemTicketLiverpool);
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void applyBenefits(TicketLiverpool ticket, IOption promoOption, List tentativePromotions, Context context, Map paymentPlnasTicket, ItemTicketLiverpool itemTicketLiverpool) {
/*  218 */     Iterator i = promoOption.getPromotions().iterator();
/*  219 */     while (i.hasNext()) {
/*  220 */       IPromotion promotion = i.next();
/*      */       
/*  222 */       Boolean tentative = Boolean.FALSE;
/*  223 */       if (tentativePromotions == null || !tentativePromotions.contains(promotion.getId())) {
/*      */         
/*  225 */         if (tentativePromotions == null) {
/*  226 */           logger.debug("No se procesó regla de tentativePromotions.");
/*      */         }
/*      */         
/*  229 */         processBenefits((Ticket)ticket, promotion, context, paymentPlnasTicket, itemTicketLiverpool);
/*      */       } else {
/*      */         
/*  232 */         tentative = Boolean.TRUE;
/*      */       } 
/*      */       
/*  235 */       if (promotion.getConditionParticipants() != null && promotion
/*  236 */         .getConditionParticipants().size() > 0) {
/*  237 */         evaluateParticipantsList(promotion, ticket, tentative, context);
/*      */       }
/*      */     } 
/*      */   }
/*      */   
/*      */   private void initializeCrmRenditionCoupons(TicketLiverpool ticket) {
/*  243 */     List crmRenditionEnabledCoupons = ticket.getCrmRenditionCoupons();
/*  244 */     if (crmRenditionEnabledCoupons != null && !crmRenditionEnabledCoupons.isEmpty()) {
/*  245 */       for (Iterator it = crmRenditionEnabledCoupons.iterator(); it.hasNext(); ) {
/*  246 */         CrmCouponDilisa crmCouponDilisa = it.next();
/*  247 */         crmCouponDilisa.setConsumed(false);
/*      */       } 
/*      */     }
/*      */   }
/*      */   
/*      */   private void filterOptionsByXtendTransaction(OperatorSession session) {
/*  253 */     TicketLiverpool ticket = (TicketLiverpool)session.getSerializedTransaction().getTransaction();
/*  254 */     List promoOptions = session.getPromoOptions();
/*  255 */     if (promoOptions != null && !promoOptions.isEmpty()) {
/*  256 */       Iterator itOptions = promoOptions.iterator();
/*      */       
/*  258 */       while (itOptions.hasNext()) {
/*  259 */         IOption option = itOptions.next();
/*  260 */         List promotions = option.getPromotions();
/*  261 */         Iterator itPromotions = promotions.iterator();
/*      */         
/*  263 */         while (itPromotions.hasNext()) {
/*  264 */           IPromotion promotion = itPromotions.next();
/*  265 */           List benefits = promotion.getBenefits();
/*  266 */           Iterator itBenefits = benefits.iterator();
/*      */           
/*  268 */           while (itBenefits.hasNext()) {
/*  269 */             IBenefit benefit = itBenefits.next();
/*      */             
/*  271 */             if ((ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && 
/*  272 */               !isXtendBenefit(benefit)) || (
/*      */               
/*  274 */               !ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && 
/*  275 */               isXtendBenefit(benefit))) {
/*  276 */               itBenefits.remove();
/*      */             }
/*      */           } 
/*      */           
/*  280 */           if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && promotion
/*  281 */             .getBenefits().size() != 2) {
/*  282 */             itPromotions.remove();
/*      */           }
/*      */         } 
/*  285 */         if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && option
/*  286 */           .getPromotions().isEmpty()) {
/*  287 */           itOptions.remove();
/*      */         }
/*      */       } 
/*      */       
/*  291 */       if (ticket.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND)) {
/*  292 */         if (!promoOptions.isEmpty()) {
/*  293 */           List newOptions = new ArrayList();
/*  294 */           newOptions.add(promoOptions.get(0));
/*  295 */           session.setPromoOptions(newOptions);
/*      */         } else {
/*  297 */           throw BcBusinessExceptionFactory.create(11687);
/*      */         } 
/*      */       }
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   private boolean isXtendBenefit(IBenefit benefit) {
/*  305 */     boolean isXtendBenefit = false;
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */     
/*      */     try {
/*  317 */       isXtendBenefit = (benefit.getBenefitType().equals("PaymentPlanBenefit") && benefit.getAttributeValueByName("account") != null && benefit.getAttributeValueByName("baseAmount") != null && benefit.getAttributeValueByName("printerMessage") != null && benefit.getAttributeValueByName("printerMessage").getValue().equals("LIVXTEND") && benefit.getAttributeValueByName("displayMessage") != null && benefit.getAttributeValueByName("displayMessage").getValue().equals("LIVXTEND") && benefit.getAttributeValueByName("account").getValue() != null && (benefit.getAttributeValueByName("account").getValue().equals("ExtendP1") || benefit.getAttributeValueByName("account").getValue().equals("ExtendP2")));
/*  318 */     } catch (PromoClientException e) {
/*  319 */       logger.debug("Error while filtering promo options by transaction.", (Throwable)e);
/*      */     } 
/*  321 */     return isXtendBenefit;
/*      */   }
/*      */   
/*      */   protected void processBenefits(Ticket ticket, IPromotion promotion, Context context, Map paymentPLansTicket, ItemTicketLiverpool itemTicketLiverpool) {
/*  325 */     StoreLiverpoolOptions so = (StoreLiverpoolOptions)context.get("storeOptions");
/*  326 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)ticket;
/*  327 */     List benefits = promotion.getBenefits();
/*  328 */     Iterator i = benefits.iterator();
/*  329 */     EvaluateCombos combos = new EvaluateCombos();
/*  330 */     List planes = new ArrayList();
/*  331 */     Map paymentsMap = new HashMap();
/*      */     
/*  333 */     while (i.hasNext()) {
/*  334 */       IBenefit benefit = i.next();
/*  335 */       String benefitType = benefit.getBenefitType();
/*      */       
/*      */       try {
/*  338 */         if (!ticketLiverpool.is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND)) {
/*  339 */           if (benefitType.equals("PaymentPlanBenefit")) {
/*  340 */             List planesMap = new ArrayList();
/*  341 */             if (paymentsMap.containsKey(promotion.getId())) {
/*  342 */               planesMap = (List)paymentsMap.get(promotion.getId());
/*  343 */               planesMap.add(benefit);
/*  344 */               paymentsMap.put(promotion.getId(), planesMap); continue;
/*      */             } 
/*  346 */             planesMap.add(benefit);
/*  347 */             paymentsMap.put(promotion.getId(), planesMap);
/*      */             continue;
/*      */           } 
/*  350 */           if (benefit.getBenefitType().equals("PercentageDiscount") || benefit
/*  351 */             .getBenefitType().equals("FixedDiscount") || benefit
/*  352 */             .getBenefitType().equals("NewPrice")) {
/*  353 */             addMonetaryBenefit(benefit, ticket, promotion, context, combos, itemTicketLiverpool); continue;
/*  354 */           }  if (benefitType.equals("GiftBenefit")) {
/*  355 */             ticket.getPromoGifts().add(benefit); continue;
/*  356 */           }  if (benefitType.equals("CouponBenefit")) {
/*  357 */             addCouponBenefit(benefit, (TicketLiverpool)ticket, promotion.getConditionParticipants(), so); continue;
/*  358 */           }  if ((benefitType.equals("FactorLoyaltyBenefit") || benefitType.equals("LoyaltyBenefit")) && 
/*  359 */             !((TicketLiverpool)ticket).isDilisaCorporated()) {
/*  360 */             addLoyaltyBenefit(benefit, ticket, promotion, promotion.getId(), itemTicketLiverpool); continue;
/*  361 */           }  if (benefitType.equals("PercentLoyaltyBenefit")) {
/*  362 */             addLoyaltyBenefit(benefit, ticket, promotion, promotion.getId(), itemTicketLiverpool); continue;
/*  363 */           }  if (benefitType.equals("CouponFixedDiscount")) {
/*  364 */             addCouponMonetaryBenefit(benefit, ticket, promotion, context); continue;
/*  365 */           }  if (benefitType.equals("TenderDiscountBenefit"))
/*  366 */             addTenderBenefit(benefit, ticket, promotion, context);  continue;
/*      */         } 
/*  368 */         if (ticketLiverpool.allowsXtendBenefits()) {
/*  369 */           processBenefitsExtends(ticket, benefit, so);
/*      */         }
/*  371 */       } catch (PromoClientException e) {
/*  372 */         logger.error(String.valueOf(e), (Throwable)e);
/*      */       } 
/*      */     } 
/*  375 */     if (!paymentsMap.isEmpty()) {
/*  376 */       paymentPLansTicket.putAll(paymentsMap);
/*      */     }
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addCouponBenefit(IBenefit benefit, TicketLiverpool ticket, List conditionParticipants, StoreLiverpoolOptions so) {
/*  384 */     String subtype = "";
/*      */     try {
/*  386 */       subtype = benefit.getAttributeValueByName("subtype").getValue();
/*  387 */     } catch (Exception e) {
/*  388 */       logger.error("Error obteniendo el parámetro subtype " + e, e);
/*      */     } 
/*      */ 
/*      */     
/*  392 */     String displayMessage = "";
/*      */     try {
/*  394 */       displayMessage = benefit.getAttributeValueByName("displayMessage").getValue();
/*  395 */       logger.debug("helper in displayMessage: " + displayMessage);
/*  396 */     } catch (Exception e) {
/*  397 */       logger.error("Error obteniendo el parámetro displayMessage " + e, e);
/*      */     } 
/*      */ 
/*      */     
/*  401 */     String printerMessage = "";
/*      */     try {
/*  403 */       printerMessage = benefit.getAttributeValueByName("printerMessage").getValue();
/*  404 */     } catch (Exception e) {
/*  405 */       logger.error("Error obteniendo el parámetro printerMessage " + e, e);
/*      */     } 
/*      */ 
/*      */     
/*  409 */     String qty = "0.000";
/*      */     try {
/*  411 */       qty = benefit.getAttributeValueByName("qty").getValue();
/*  412 */     } catch (Exception e) {
/*  413 */       logger.error("Error obteniendo el parámetro qty " + e, e);
/*      */     } 
/*      */ 
/*      */     
/*  417 */     String validityDays = "0";
/*      */     try {
/*  419 */       validityDays = benefit.getAttributeValueByName("validity-days").getValue();
/*  420 */     } catch (Exception e) {
/*  421 */       logger.error("Error obteniendo el parámetro validity-days " + e, e);
/*      */     } 
/*      */ 
/*      */     
/*  425 */     String couponId = "";
/*      */     try {
/*  427 */       couponId = benefit.getAttributeValueByName("couponId").getValue();
/*  428 */     } catch (Exception e) {
/*  429 */       logger.error("Error obteniendo el parámetro couponId " + e, e);
/*      */     } 
/*      */     
/*  432 */     if (subtype.equalsIgnoreCase("NEXTOFFER-DILISA")) {
/*      */       
/*  434 */       CrmCouponDilisa crmCouponDilisa = new CrmCouponDilisa();
/*  435 */       crmCouponDilisa.setDisplayMessage(displayMessage);
/*  436 */       crmCouponDilisa.setCouponQty(qty);
/*  437 */       crmCouponDilisa.setValidDays(validityDays);
/*  438 */       crmCouponDilisa.setPrintMessage(printerMessage);
/*  439 */       crmCouponDilisa.setCouponId(couponId);
/*  440 */       if (so.isShowExtendedRepresentation()) {
/*  441 */         crmCouponDilisa.setDinamycMessageCoupon(new DinamycMessageCoupon(printerMessage));
/*      */       }
/*  443 */       ticket.addCrmDilisaPromotions(crmCouponDilisa);
/*      */       
/*  445 */       if (Integer.parseInt(validityDays) > ticket.getCrmCouponValidDays()) {
/*  446 */         ticket.setCrmCouponValidDays(Integer.parseInt(validityDays));
/*      */       }
/*      */     }
/*  449 */     else if (subtype.equalsIgnoreCase("NEXTOFFER-ITEM")) {
/*      */       
/*  451 */       CrmCouponItem crmCouponItem = new CrmCouponItem();
/*  452 */       crmCouponItem.setDisplayMessage(displayMessage);
/*  453 */       crmCouponItem.setCouponQty(qty);
/*      */       
/*  455 */       List appliedLines = benefit.getAppliedLines();
/*  456 */       if (appliedLines != null && appliedLines.size() > 0) {
/*  457 */         Iterator it = appliedLines.iterator();
/*  458 */         IResponseLine line = null;
/*  459 */         while (it.hasNext()) {
/*  460 */           line = it.next();
/*      */           
/*  462 */           ItemTicket itemTicket = ticket.getItemTicket(line.getSequence());
/*  463 */           if (itemTicket != null) {
/*  464 */             Double price = Double.valueOf(itemTicket.getExtendedPrice().toString());
/*  465 */             if (crmCouponItem.getHighestItemPrice().doubleValue() < price.doubleValue()) {
/*  466 */               crmCouponItem.setHighestItemPrice(price);
/*      */             }
/*      */           } 
/*      */         } 
/*  470 */         ticket.addCrmItemPromotions(crmCouponItem);
/*      */       } 
/*  472 */     } else if (subtype.equalsIgnoreCase("NEXTOFFER-CRM-SIEBEL")) {
/*      */       
/*  474 */       CrmCouponSiebel crmCouponSiebel = new CrmCouponSiebel();
/*  475 */       crmCouponSiebel.setDisplayMessage(displayMessage);
/*  476 */       crmCouponSiebel.setCouponQty(qty);
/*  477 */       crmCouponSiebel.setValidDays(validityDays);
/*  478 */       crmCouponSiebel.setPrintMessage(printerMessage);
/*  479 */       crmCouponSiebel.setCouponId(couponId);
/*      */       
/*  481 */       String idOferta = getIdCamañaCrm(conditionParticipants);
/*  482 */       crmCouponSiebel.setIdOferta(idOferta);
/*      */       
/*  484 */       ticket.addCrmSiebelPromotions(crmCouponSiebel);
/*      */       
/*  486 */       if (Integer.parseInt(validityDays) > ticket.getCrmCouponValidDays()) {
/*  487 */         ticket.setCrmCouponValidDays(Integer.parseInt(validityDays));
/*      */       }
/*      */     }
/*  490 */     else if (subtype.equalsIgnoreCase("NEXTOFFER-CRM-LOYALTY")) {
/*      */       
/*  492 */       CrmCouponLoyalty crmCouponLoyalty = new CrmCouponLoyalty();
/*  493 */       crmCouponLoyalty.setDisplayMessage(displayMessage);
/*  494 */       crmCouponLoyalty.setCouponQty(qty);
/*  495 */       crmCouponLoyalty.setValidDays(validityDays);
/*  496 */       crmCouponLoyalty.setPrintMessage(printerMessage);
/*  497 */       crmCouponLoyalty.setCouponId(couponId);
/*      */       
/*  499 */       String productNumber = getIdCamañaCrm(conditionParticipants);
/*  500 */       crmCouponLoyalty.setProductNumber(productNumber);
/*      */       
/*  502 */       ticket.addCrmLoyaltyPromotions(crmCouponLoyalty);
/*      */       
/*  504 */       if (Integer.parseInt(validityDays) > ticket.getCrmCouponValidDays()) {
/*  505 */         ticket.setCrmCouponValidDays(Integer.parseInt(validityDays));
/*      */       }
/*      */     }
/*      */     else {
/*      */       
/*  510 */       List tipoCrmList = so.getCrm();
/*  511 */       if (tipoCrmList != null && tipoCrmList.size() > 0) {
/*      */         
/*  513 */         Iterator iTipoCrm = tipoCrmList.iterator();
/*  514 */         while (iTipoCrm.hasNext()) {
/*  515 */           TipoCrm tipoCrm = iTipoCrm.next();
/*  516 */           if (subtype.equalsIgnoreCase("CRM-" + tipoCrm.getId())) {
/*  517 */             CrmCouponInternet crmCouponInternet = new CrmCouponInternet();
/*  518 */             crmCouponInternet.setDisplayMessage(displayMessage);
/*  519 */             crmCouponInternet.setPrintMessage(printerMessage);
/*  520 */             ticket.addCrmInternetPromotions(crmCouponInternet);
/*      */             break;
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   private boolean isChangedEmployeeDiscount(Ticket ticket, Context context) throws PromoClientException {
/*  531 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  532 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  533 */     OperatorSession session = (OperatorSession)context.get("session");
/*      */     
/*  535 */     boolean isStoreAutomaticDiscount = Util.isStoreAutomaticDiscount(storeOptions, ticketLiverpool);
/*  536 */     if (!isStoreAutomaticDiscount || (ticketLiverpool != null && !ticketLiverpool.isEmployeeTransaction())) return false;
/*      */ 
/*      */     
/*  539 */     List promoOptions = session.getPromoOptions();
/*  540 */     IOption promoOption = promoOptions.get(ticket.getPromoOptionSelected().intValue());
/*  541 */     List promotions = promoOption.getPromotions();
/*  542 */     Iterator i = promotions.iterator();
/*  543 */     while (i.hasNext()) {
/*  544 */       IPromotion promotion = i.next();
/*  545 */       List benefits = promotion.getBenefits();
/*  546 */       Iterator j = benefits.iterator();
/*  547 */       while (j.hasNext()) {
/*  548 */         IBenefit benefit = j.next();
/*  549 */         String benefitType = benefit.getBenefitType();
/*  550 */         if (benefit.getBenefitType().equals("PercentageDiscount") || benefit
/*  551 */           .getBenefitType().equals("FixedDiscount") || benefit
/*  552 */           .getBenefitType().equals("NewPrice")) {
/*  553 */           Iterator l = benefit.getAppliedLines().iterator();
/*  554 */           while (l.hasNext()) {
/*  555 */             IResponseLine responseLine = l.next();
/*      */             try {
/*  557 */               String promoId = promotion.getId();
/*  558 */               ItemBenefitLiverpool itemBenefitLiverpool = new ItemBenefitLiverpool(promoId, benefit, responseLine);
/*  559 */               if (!Util.isBenefitEmploye(itemBenefitLiverpool.getTlogMessage(), "label.list.promo", "CASA")) {
/*  560 */                 logger.debug("itemBenefit.getTlogMessage():" + itemBenefitLiverpool.getTlogMessage());
/*  561 */                 return false;
/*      */               } 
/*  563 */             } catch (Exception e) {
/*  564 */               return false;
/*      */             } 
/*      */           }  continue;
/*  567 */         }  if (benefitType.equals("PaymentPlanBenefit")) {
/*      */           try {
/*  569 */             int planId = 0;
/*  570 */             if (benefit.getAttributeValueByName("planId") != null)
/*      */             {
/*  572 */               planId = Integer.valueOf(benefit.getAttributeValueByName("planId").getValue()).intValue();
/*      */             }
/*      */             
/*  575 */             if (planId != 0 && planId != 885 && planId != 886 && planId != 78) {
/*  576 */               logger.debug("planId :" + planId);
/*  577 */               return false;
/*      */             }
/*      */           
/*  580 */           } catch (Exception e) {
/*  581 */             return false;
/*      */           } 
/*      */         }
/*      */       } 
/*      */     } 
/*  586 */     return true;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private String getIdCamañaCrm(List conditionParticipants) {
/*  594 */     String idCampañaCrm = "0";
/*      */     
/*  596 */     if (conditionParticipants != null && conditionParticipants.size() > 0) {
/*  597 */       Iterator i = conditionParticipants.iterator();
/*  598 */       while (i.hasNext()) {
/*  599 */         IResponseLine line = i.next();
/*  600 */         String lineType = line.getLineType();
/*  601 */         if (lineType.equalsIgnoreCase("event")) {
/*      */           try {
/*  603 */             String id = (String)line.getAttributeValueByName("id");
/*  604 */             idCampañaCrm = id;
/*  605 */           } catch (PromoClientException e) {
/*  606 */             logger.error("Error getAttributeValueByName id Coupon:" + e, (Throwable)e);
/*      */           } 
/*      */         }
/*      */       } 
/*      */     } 
/*      */     
/*  612 */     return idCampañaCrm;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addMonetaryBenefit(IBenefit benefit, Ticket ticket, IPromotion promotion, Context context, EvaluateCombos combos, ItemTicketLiverpool itemTicketLiverpool) throws PromoClientException {
/*      */     // Byte code:
/*      */     //   0: aload_2
/*      */     //   1: checkcast com/synthesis/bridge/liverpool/bcore/entities/transactions/TicketLiverpool
/*      */     //   4: astore #7
/*      */     //   6: aload_3
/*      */     //   7: invokeinterface getId : ()Ljava/lang/String;
/*      */     //   12: astore #8
/*      */     //   14: aload_2
/*      */     //   15: invokevirtual getPromoDiscountTotal : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   18: ifnull -> 28
/*      */     //   21: aload_2
/*      */     //   22: invokevirtual getPromoDiscountTotal : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   25: goto -> 31
/*      */     //   28: getstatic com/synthesis/bridge/bcore/util/DecimalNumber.ZERO : Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   31: astore #9
/*      */     //   33: aload_2
/*      */     //   34: invokevirtual getPromoDiscountTotal : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   37: ifnull -> 47
/*      */     //   40: aload_2
/*      */     //   41: invokevirtual getPromoDiscountableTotal : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   44: goto -> 50
/*      */     //   47: getstatic com/synthesis/bridge/bcore/util/DecimalNumber.ZERO : Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   50: astore #10
/*      */     //   52: aload_1
/*      */     //   53: invokeinterface getAppliedLines : ()Ljava/util/List;
/*      */     //   58: invokeinterface iterator : ()Ljava/util/Iterator;
/*      */     //   63: astore #11
/*      */     //   65: aload_0
/*      */     //   66: aload_2
/*      */     //   67: aload #4
/*      */     //   69: invokespecial isChangedEmployeeDiscount : (Lcom/synthesis/bridge/bcore/entities/transactions/Ticket;Lcom/synthesis/bridge/bcore/core/Context;)Z
/*      */     //   72: istore #12
/*      */     //   74: getstatic com/synthesis/bridge/bcore/util/DecimalNumber.ZERO : Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   77: astore #13
/*      */     //   79: aload #4
/*      */     //   81: ldc 'amountTentativeBenefit'
/*      */     //   83: invokevirtual get : (Ljava/lang/String;)Ljava/lang/Object;
/*      */     //   86: ifnull -> 101
/*      */     //   89: aload #4
/*      */     //   91: ldc 'amountTentativeBenefit'
/*      */     //   93: invokevirtual get : (Ljava/lang/String;)Ljava/lang/Object;
/*      */     //   96: checkcast com/synthesis/bridge/bcore/util/DecimalNumber
/*      */     //   99: astore #13
/*      */     //   101: getstatic com/synthesis/bridge/liverpool/bcore/business/rules/promo/ApplyBenefitsItemLiverpoolRule.logger : Lorg/slf4j/Logger;
/*      */     //   104: new java/lang/StringBuffer
/*      */     //   107: dup
/*      */     //   108: invokespecial <init> : ()V
/*      */     //   111: ldc 'applyChangeEmployeeDiscount:'
/*      */     //   113: invokevirtual append : (Ljava/lang/String;)Ljava/lang/StringBuffer;
/*      */     //   116: iload #12
/*      */     //   118: invokevirtual append : (Z)Ljava/lang/StringBuffer;
/*      */     //   121: invokevirtual toString : ()Ljava/lang/String;
/*      */     //   124: invokeinterface debug : (Ljava/lang/String;)V
/*      */     //   129: getstatic com/synthesis/bridge/liverpool/bcore/business/rules/promo/ApplyBenefitsItemLiverpoolRule.class$com$synthesis$bridge$bcore$daos$ITerminalDAO : Ljava/lang/Class;
/*      */     //   132: ifnonnull -> 147
/*      */     //   135: ldc 'com.synthesis.bridge.bcore.daos.ITerminalDAO'
/*      */     //   137: invokestatic class$ : (Ljava/lang/String;)Ljava/lang/Class;
/*      */     //   140: dup
/*      */     //   141: putstatic com/synthesis/bridge/liverpool/bcore/business/rules/promo/ApplyBenefitsItemLiverpoolRule.class$com$synthesis$bridge$bcore$daos$ITerminalDAO : Ljava/lang/Class;
/*      */     //   144: goto -> 150
/*      */     //   147: getstatic com/synthesis/bridge/liverpool/bcore/business/rules/promo/ApplyBenefitsItemLiverpoolRule.class$com$synthesis$bridge$bcore$daos$ITerminalDAO : Ljava/lang/Class;
/*      */     //   150: invokestatic create : (Ljava/lang/Class;)Lcom/synthesis/fwk/persistence/dao/IDAO;
/*      */     //   153: checkcast com/synthesis/bridge/bcore/daos/ITerminalDAO
/*      */     //   156: astore #14
/*      */     //   158: aload #4
/*      */     //   160: aload #14
/*      */     //   162: invokestatic isKioskoTerminal : (Lcom/synthesis/bridge/bcore/core/Context;Lcom/synthesis/bridge/bcore/daos/ITerminalDAO;)Z
/*      */     //   165: istore #15
/*      */     //   167: aload #11
/*      */     //   169: invokeinterface hasNext : ()Z
/*      */     //   174: ifeq -> 1026
/*      */     //   177: aload #11
/*      */     //   179: invokeinterface next : ()Ljava/lang/Object;
/*      */     //   184: checkcast ar/com/retailsolutions/promo/client/IResponseLine
/*      */     //   187: astore #16
/*      */     //   189: aload_2
/*      */     //   190: aload #16
/*      */     //   192: invokeinterface getSequence : ()I
/*      */     //   197: invokevirtual getItemTicket : (I)Lcom/synthesis/bridge/bcore/entities/transactions/ItemTicket;
/*      */     //   200: checkcast com/synthesis/bridge/liverpool/bcore/entities/business/ItemTicketLiverpool
/*      */     //   203: astore #17
/*      */     //   205: aload #17
/*      */     //   207: ifnull -> 1023
/*      */     //   210: aload #17
/*      */     //   212: invokevirtual getPromoOptionSelected : ()Ljava/util/Map;
/*      */     //   215: ifnull -> 1023
/*      */     //   218: aload #17
/*      */     //   220: aload_3
/*      */     //   221: invokeinterface getId : ()Ljava/lang/String;
/*      */     //   226: aload #16
/*      */     //   228: invokeinterface getSequence : ()I
/*      */     //   233: invokestatic valueOf : (I)Ljava/lang/String;
/*      */     //   236: invokestatic isValidBenefit : (Lcom/synthesis/bridge/liverpool/bcore/entities/business/ItemTicketLiverpool;Ljava/lang/String;Ljava/lang/String;)Z
/*      */     //   239: ifeq -> 1023
/*      */     //   242: aload #6
/*      */     //   244: invokevirtual getPromoSequence : ()I
/*      */     //   247: aload #16
/*      */     //   249: invokeinterface getSequence : ()I
/*      */     //   254: if_icmpne -> 1023
/*      */     //   257: new com/synthesis/bridge/liverpool/bcore/entities/transactions/ItemBenefitLiverpool
/*      */     //   260: dup
/*      */     //   261: aload #8
/*      */     //   263: aload_1
/*      */     //   264: aload #16
/*      */     //   266: invokespecial <init> : (Ljava/lang/String;Lar/com/retailsolutions/promo/client/IBenefit;Lar/com/retailsolutions/promo/client/IResponseLine;)V
/*      */     //   269: astore #18
/*      */     //   271: aload_1
/*      */     //   272: invokeinterface getBenefitType : ()Ljava/lang/String;
/*      */     //   277: ldc 'PercentageDiscount'
/*      */     //   279: invokevirtual equals : (Ljava/lang/Object;)Z
/*      */     //   282: ifne -> 313
/*      */     //   285: aload_1
/*      */     //   286: invokeinterface getBenefitType : ()Ljava/lang/String;
/*      */     //   291: ldc 'FixedDiscount'
/*      */     //   293: invokevirtual equals : (Ljava/lang/Object;)Z
/*      */     //   296: ifne -> 313
/*      */     //   299: aload_1
/*      */     //   300: invokeinterface getBenefitType : ()Ljava/lang/String;
/*      */     //   305: ldc 'NewPrice'
/*      */     //   307: invokevirtual equals : (Ljava/lang/Object;)Z
/*      */     //   310: ifeq -> 351
/*      */     //   313: aload_0
/*      */     //   314: aload #17
/*      */     //   316: invokespecial getItemGrossPrice : (Lcom/synthesis/bridge/liverpool/bcore/entities/business/ItemTicketLiverpool;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   319: aload_0
/*      */     //   320: aload #17
/*      */     //   322: invokespecial getItemDiscounts : (Lcom/synthesis/bridge/liverpool/bcore/entities/business/ItemTicketLiverpool;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   325: invokevirtual sub : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   328: astore #19
/*      */     //   330: aload_0
/*      */     //   331: aload #16
/*      */     //   333: invokespecial getCurrentDiscount : (Lar/com/retailsolutions/promo/client/IResponseLine;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   336: astore #20
/*      */     //   338: aload #20
/*      */     //   340: aload #19
/*      */     //   342: invokevirtual greater : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Z
/*      */     //   345: ifeq -> 351
/*      */     //   348: goto -> 167
/*      */     //   351: aload #17
/*      */     //   353: ifnull -> 417
/*      */     //   356: aload #17
/*      */     //   358: invokevirtual isAnnulled : ()Z
/*      */     //   361: ifne -> 417
/*      */     //   364: aload #17
/*      */     //   366: invokevirtual getAnnulledBy : ()Ljava/lang/Integer;
/*      */     //   369: ifnonnull -> 417
/*      */     //   372: aload #17
/*      */     //   374: invokevirtual isHasAmountDefault : ()Z
/*      */     //   377: ifne -> 417
/*      */     //   380: aload #17
/*      */     //   382: invokevirtual isVoidFlag : ()Z
/*      */     //   385: ifne -> 417
/*      */     //   388: aload #17
/*      */     //   390: invokevirtual isVoiding : ()Z
/*      */     //   393: ifne -> 417
/*      */     //   396: aload #17
/*      */     //   398: invokevirtual getVoidedItems : ()Ljava/util/List;
/*      */     //   401: ifnull -> 420
/*      */     //   404: aload #17
/*      */     //   406: invokevirtual getVoidedItems : ()Ljava/util/List;
/*      */     //   409: invokeinterface size : ()I
/*      */     //   414: ifle -> 420
/*      */     //   417: goto -> 167
/*      */     //   420: aload #18
/*      */     //   422: invokevirtual getValue : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   425: astore #19
/*      */     //   427: aload #17
/*      */     //   429: ifnull -> 1000
/*      */     //   432: aload #17
/*      */     //   434: invokevirtual getItem : ()Lcom/synthesis/bridge/bcore/entities/IItem;
/*      */     //   437: ifnull -> 540
/*      */     //   440: aload #17
/*      */     //   442: invokevirtual getItem : ()Lcom/synthesis/bridge/bcore/entities/IItem;
/*      */     //   445: invokeinterface getParent : ()Lcom/synthesis/bridge/bcore/entities/IItem;
/*      */     //   450: ifnull -> 471
/*      */     //   453: aload #18
/*      */     //   455: invokevirtual getTlogMessage : ()Ljava/lang/String;
/*      */     //   458: ldc 'label.list.promo'
/*      */     //   460: ldc 'CASA'
/*      */     //   462: invokestatic isBenefitEmploye : (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
/*      */     //   465: ifeq -> 471
/*      */     //   468: goto -> 167
/*      */     //   471: aload #17
/*      */     //   473: invokevirtual getItem : ()Lcom/synthesis/bridge/bcore/entities/IItem;
/*      */     //   476: invokeinterface getPrice : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   481: ifnull -> 516
/*      */     //   484: aload #18
/*      */     //   486: invokevirtual getNewPrice : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   489: ifnull -> 516
/*      */     //   492: aload #17
/*      */     //   494: invokevirtual getItem : ()Lcom/synthesis/bridge/bcore/entities/IItem;
/*      */     //   497: invokeinterface getPrice : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   502: aload #18
/*      */     //   504: invokevirtual getNewPrice : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   507: invokevirtual less : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Z
/*      */     //   510: ifeq -> 540
/*      */     //   513: goto -> 167
/*      */     //   516: aload #17
/*      */     //   518: invokevirtual getExtendedPrice : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   521: ifnull -> 540
/*      */     //   524: aload #17
/*      */     //   526: invokevirtual getExtendedPrice : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   529: aload #19
/*      */     //   531: invokevirtual less : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Z
/*      */     //   534: ifeq -> 540
/*      */     //   537: goto -> 167
/*      */     //   540: aload #17
/*      */     //   542: invokevirtual getPromocionesTemporales : ()Ljava/util/List;
/*      */     //   545: ifnonnull -> 560
/*      */     //   548: aload #17
/*      */     //   550: new java/util/ArrayList
/*      */     //   553: dup
/*      */     //   554: invokespecial <init> : ()V
/*      */     //   557: invokevirtual setPromocionesTemporales : (Ljava/util/List;)V
/*      */     //   560: aload #18
/*      */     //   562: invokevirtual getBenefitType : ()Ljava/lang/String;
/*      */     //   565: ldc 'PercentageDiscount'
/*      */     //   567: invokevirtual equals : (Ljava/lang/Object;)Z
/*      */     //   570: ifeq -> 650
/*      */     //   573: aload #18
/*      */     //   575: new java/lang/StringBuffer
/*      */     //   578: dup
/*      */     //   579: invokespecial <init> : ()V
/*      */     //   582: aload #18
/*      */     //   584: invokevirtual getDisplayMessage : ()Ljava/lang/String;
/*      */     //   587: invokevirtual append : (Ljava/lang/String;)Ljava/lang/StringBuffer;
/*      */     //   590: ldc_w ' %'
/*      */     //   593: invokevirtual append : (Ljava/lang/String;)Ljava/lang/StringBuffer;
/*      */     //   596: aload #18
/*      */     //   598: invokevirtual getDiscountPercentage : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   601: invokevirtual intValue : ()I
/*      */     //   604: invokevirtual append : (I)Ljava/lang/StringBuffer;
/*      */     //   607: invokevirtual toString : ()Ljava/lang/String;
/*      */     //   610: invokevirtual setDisplayMessage : (Ljava/lang/String;)V
/*      */     //   613: aload #18
/*      */     //   615: new java/lang/StringBuffer
/*      */     //   618: dup
/*      */     //   619: invokespecial <init> : ()V
/*      */     //   622: aload #18
/*      */     //   624: invokevirtual getPrinterMessage : ()Ljava/lang/String;
/*      */     //   627: invokevirtual append : (Ljava/lang/String;)Ljava/lang/StringBuffer;
/*      */     //   630: ldc_w ' % '
/*      */     //   633: invokevirtual append : (Ljava/lang/String;)Ljava/lang/StringBuffer;
/*      */     //   636: aload #18
/*      */     //   638: invokevirtual getDiscountPercentage : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   641: invokevirtual append : (Ljava/lang/Object;)Ljava/lang/StringBuffer;
/*      */     //   644: invokevirtual toString : ()Ljava/lang/String;
/*      */     //   647: invokevirtual setPrinterMessage : (Ljava/lang/String;)V
/*      */     //   650: aload #17
/*      */     //   652: invokevirtual getPromocionesTemporales : ()Ljava/util/List;
/*      */     //   655: aload #18
/*      */     //   657: invokeinterface add : (Ljava/lang/Object;)Z
/*      */     //   662: pop
/*      */     //   663: aload #17
/*      */     //   665: invokevirtual isReturned : ()Z
/*      */     //   668: ifeq -> 679
/*      */     //   671: aload #17
/*      */     //   673: invokevirtual isVoiding : ()Z
/*      */     //   676: ifne -> 695
/*      */     //   679: aload #17
/*      */     //   681: invokevirtual isReturned : ()Z
/*      */     //   684: ifne -> 702
/*      */     //   687: aload #17
/*      */     //   689: invokevirtual isVoiding : ()Z
/*      */     //   692: ifne -> 702
/*      */     //   695: aload #19
/*      */     //   697: invokevirtual negate : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   700: astore #19
/*      */     //   702: aload #18
/*      */     //   704: invokevirtual getDiscountPercentage : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   707: ifnull -> 743
/*      */     //   710: aload #18
/*      */     //   712: invokevirtual getTlogMessage : ()Ljava/lang/String;
/*      */     //   715: ldc 'label.list.promo'
/*      */     //   717: ldc 'CASA'
/*      */     //   719: invokestatic isBenefitEmploye : (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
/*      */     //   722: ifeq -> 743
/*      */     //   725: aload #7
/*      */     //   727: aload #7
/*      */     //   729: invokevirtual getTotalCasaDiscount : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   732: aload #19
/*      */     //   734: invokevirtual add : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   737: invokevirtual setTotalCasaDiscount : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)V
/*      */     //   740: goto -> 758
/*      */     //   743: aload #7
/*      */     //   745: aload #7
/*      */     //   747: invokevirtual getTotalPromoDiscountToShow : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   750: aload #19
/*      */     //   752: invokevirtual add : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   755: invokevirtual setTotalPromoDiscountToShow : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)V
/*      */     //   758: iload #15
/*      */     //   760: ifeq -> 771
/*      */     //   763: aload #17
/*      */     //   765: invokevirtual isDiscountableSBB : ()Z
/*      */     //   768: goto -> 776
/*      */     //   771: aload #17
/*      */     //   773: invokevirtual isDiscountable : ()Z
/*      */     //   776: istore #20
/*      */     //   778: aload #7
/*      */     //   780: invokevirtual isEmployeeTransaction : ()Z
/*      */     //   783: ifeq -> 877
/*      */     //   786: aload #18
/*      */     //   788: invokevirtual getTlogMessage : ()Ljava/lang/String;
/*      */     //   791: ldc 'label.list.promo'
/*      */     //   793: ldc 'CASA'
/*      */     //   795: invokestatic isBenefitEmploye : (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
/*      */     //   798: ifeq -> 822
/*      */     //   801: aload #17
/*      */     //   803: invokevirtual getDiscounts : ()Ljava/util/List;
/*      */     //   806: ifnull -> 877
/*      */     //   809: aload #17
/*      */     //   811: invokevirtual getDiscounts : ()Ljava/util/List;
/*      */     //   814: invokeinterface size : ()I
/*      */     //   819: ifle -> 877
/*      */     //   822: iload #12
/*      */     //   824: ifeq -> 865
/*      */     //   827: iload #20
/*      */     //   829: ifne -> 865
/*      */     //   832: aload_1
/*      */     //   833: ldc_w 'TLOGMessage'
/*      */     //   836: invokeinterface getAttributeValueByName : (Ljava/lang/String;)Lar/com/retailsolutions/promo/client/IAttribute;
/*      */     //   841: invokeinterface getValue : ()Ljava/lang/String;
/*      */     //   846: ldc 'label.list.promo'
/*      */     //   848: ldc 'CASA'
/*      */     //   850: invokestatic isBenefitEmploye : (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
/*      */     //   853: ifeq -> 865
/*      */     //   856: aload #17
/*      */     //   858: iconst_0
/*      */     //   859: invokevirtual setDiscountable : (Z)V
/*      */     //   862: goto -> 871
/*      */     //   865: aload #17
/*      */     //   867: iconst_1
/*      */     //   868: invokevirtual setDiscountable : (Z)V
/*      */     //   871: aload #17
/*      */     //   873: iconst_1
/*      */     //   874: invokevirtual setMustSendToPromo : (Z)V
/*      */     //   877: aload #7
/*      */     //   879: invokevirtual isEmployeeTransaction : ()Z
/*      */     //   882: ifeq -> 906
/*      */     //   885: aload #18
/*      */     //   887: invokevirtual getTlogMessage : ()Ljava/lang/String;
/*      */     //   890: ldc 'label.list.promo'
/*      */     //   892: ldc 'CASA'
/*      */     //   894: invokestatic isBenefitEmploye : (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
/*      */     //   897: ifeq -> 906
/*      */     //   900: aload #17
/*      */     //   902: iconst_1
/*      */     //   903: invokevirtual setHasCasaDiscount : (Z)V
/*      */     //   906: aload #7
/*      */     //   908: invokevirtual isGravty : ()Z
/*      */     //   911: ifeq -> 934
/*      */     //   914: aload #18
/*      */     //   916: invokevirtual getTlogMessage : ()Ljava/lang/String;
/*      */     //   919: ldc_w 'LEALTAD'
/*      */     //   922: invokevirtual equals : (Ljava/lang/Object;)Z
/*      */     //   925: ifeq -> 934
/*      */     //   928: aload #17
/*      */     //   930: iconst_1
/*      */     //   931: invokevirtual setColorLinesGravity : (Z)V
/*      */     //   934: aload #17
/*      */     //   936: aload #17
/*      */     //   938: invokevirtual getDiscountPromoTotal : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   941: aload #19
/*      */     //   943: invokevirtual add : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   946: invokevirtual setDiscountPromoTotal : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)V
/*      */     //   949: aload_0
/*      */     //   950: aload_3
/*      */     //   951: invokevirtual validateTentativeBenefits : (Lar/com/retailsolutions/promo/client/IPromotion;)Z
/*      */     //   954: ifeq -> 966
/*      */     //   957: aload #13
/*      */     //   959: aload #19
/*      */     //   961: invokevirtual add : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   964: astore #13
/*      */     //   966: aload #9
/*      */     //   968: aload #19
/*      */     //   970: invokevirtual add : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   973: astore #9
/*      */     //   975: aload #17
/*      */     //   977: invokevirtual getItem : ()Lcom/synthesis/bridge/bcore/entities/IItem;
/*      */     //   980: invokeinterface getDiscountsNotAllowed : ()Ljava/lang/Boolean;
/*      */     //   985: invokevirtual booleanValue : ()Z
/*      */     //   988: ifne -> 1000
/*      */     //   991: aload #10
/*      */     //   993: aload #19
/*      */     //   995: invokevirtual add : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   998: astore #10
/*      */     //   1000: goto -> 1026
/*      */     //   1003: astore #18
/*      */     //   1005: getstatic com/synthesis/bridge/liverpool/bcore/business/rules/promo/ApplyBenefitsItemLiverpoolRule.logger : Lorg/slf4j/Logger;
/*      */     //   1008: aload #18
/*      */     //   1010: invokevirtual getMessage : ()Ljava/lang/String;
/*      */     //   1013: aload #18
/*      */     //   1015: invokeinterface error : (Ljava/lang/String;Ljava/lang/Throwable;)V
/*      */     //   1020: goto -> 1026
/*      */     //   1023: goto -> 167
/*      */     //   1026: aload_2
/*      */     //   1027: aload #9
/*      */     //   1029: invokevirtual isNegative : ()Z
/*      */     //   1032: ifeq -> 1040
/*      */     //   1035: aload #9
/*      */     //   1037: goto -> 1045
/*      */     //   1040: aload #9
/*      */     //   1042: invokevirtual negate : ()Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   1045: invokevirtual setPromoDiscountTotal : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)V
/*      */     //   1048: aload_2
/*      */     //   1049: aload #10
/*      */     //   1051: invokevirtual setPromoDiscountableTotal : (Lcom/synthesis/bridge/bcore/util/DecimalNumber;)V
/*      */     //   1054: aload #4
/*      */     //   1056: ldc 'amountTentativeBenefit'
/*      */     //   1058: aload #13
/*      */     //   1060: invokevirtual put : (Ljava/lang/String;Ljava/lang/Object;)V
/*      */     //   1063: return
/*      */     // Line number table:
/*      */     //   Java source line number -> byte code offset
/*      */     //   #625	-> 0
/*      */     //   #626	-> 6
/*      */     //   #628	-> 14
/*      */     //   #630	-> 33
/*      */     //   #631	-> 41
/*      */     //   #632	-> 52
/*      */     //   #633	-> 65
/*      */     //   #635	-> 74
/*      */     //   #636	-> 79
/*      */     //   #637	-> 89
/*      */     //   #639	-> 101
/*      */     //   #641	-> 129
/*      */     //   #642	-> 158
/*      */     //   #644	-> 167
/*      */     //   #645	-> 177
/*      */     //   #647	-> 189
/*      */     //   #649	-> 205
/*      */     //   #650	-> 221
/*      */     //   #651	-> 244
/*      */     //   #655	-> 257
/*      */     //   #658	-> 271
/*      */     //   #659	-> 300
/*      */     //   #660	-> 313
/*      */     //   #661	-> 330
/*      */     //   #676	-> 338
/*      */     //   #677	-> 348
/*      */     //   #683	-> 351
/*      */     //   #684	-> 374
/*      */     //   #685	-> 398
/*      */     //   #686	-> 417
/*      */     //   #689	-> 420
/*      */     //   #691	-> 427
/*      */     //   #692	-> 432
/*      */     //   #695	-> 440
/*      */     //   #696	-> 455
/*      */     //   #697	-> 468
/*      */     //   #702	-> 471
/*      */     //   #703	-> 492
/*      */     //   #704	-> 513
/*      */     //   #706	-> 516
/*      */     //   #707	-> 524
/*      */     //   #708	-> 537
/*      */     //   #713	-> 540
/*      */     //   #714	-> 548
/*      */     //   #717	-> 560
/*      */     //   #718	-> 573
/*      */     //   #719	-> 584
/*      */     //   #718	-> 610
/*      */     //   #720	-> 613
/*      */     //   #721	-> 624
/*      */     //   #720	-> 647
/*      */     //   #724	-> 650
/*      */     //   #733	-> 663
/*      */     //   #734	-> 681
/*      */     //   #737	-> 695
/*      */     //   #742	-> 702
/*      */     //   #743	-> 712
/*      */     //   #744	-> 725
/*      */     //   #746	-> 743
/*      */     //   #747	-> 747
/*      */     //   #746	-> 755
/*      */     //   #750	-> 758
/*      */     //   #753	-> 778
/*      */     //   #754	-> 788
/*      */     //   #757	-> 803
/*      */     //   #759	-> 822
/*      */     //   #760	-> 836
/*      */     //   #763	-> 856
/*      */     //   #765	-> 865
/*      */     //   #767	-> 871
/*      */     //   #772	-> 877
/*      */     //   #773	-> 887
/*      */     //   #774	-> 900
/*      */     //   #776	-> 906
/*      */     //   #777	-> 928
/*      */     //   #780	-> 934
/*      */     //   #783	-> 949
/*      */     //   #784	-> 957
/*      */     //   #787	-> 966
/*      */     //   #788	-> 975
/*      */     //   #789	-> 991
/*      */     //   #794	-> 1000
/*      */     //   #792	-> 1003
/*      */     //   #793	-> 1005
/*      */     //   #795	-> 1020
/*      */     //   #797	-> 1023
/*      */     //   #798	-> 1026
/*      */     //   #799	-> 1048
/*      */     //   #800	-> 1054
/*      */     //   #802	-> 1063
/*      */     // Local variable table:
/*      */     //   start	length	slot	name	descriptor
/*      */     //   330	21	19	itemNetPrice	Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   338	13	20	currentDiscount	Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   778	222	20	discountable	Z
/*      */     //   271	729	18	itemBenefit	Lcom/synthesis/bridge/bcore/entities/transactions/ItemBenefit;
/*      */     //   427	573	19	promoDiscount	Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   1005	15	18	e	Lar/com/retailsolutions/promo/client/util/PromoClientException;
/*      */     //   189	834	16	responseLine	Lar/com/retailsolutions/promo/client/IResponseLine;
/*      */     //   205	818	17	itemTicket	Lcom/synthesis/bridge/liverpool/bcore/entities/business/ItemTicketLiverpool;
/*      */     //   0	1064	0	this	Lcom/synthesis/bridge/liverpool/bcore/business/rules/promo/ApplyBenefitsItemLiverpoolRule;
/*      */     //   0	1064	1	benefit	Lar/com/retailsolutions/promo/client/IBenefit;
/*      */     //   0	1064	2	ticket	Lcom/synthesis/bridge/bcore/entities/transactions/Ticket;
/*      */     //   0	1064	3	promotion	Lar/com/retailsolutions/promo/client/IPromotion;
/*      */     //   0	1064	4	context	Lcom/synthesis/bridge/bcore/core/Context;
/*      */     //   0	1064	5	combos	Lcom/synthesis/bridge/liverpool/bcore/business/rules/promo/EvaluateCombos;
/*      */     //   0	1064	6	itemTicketLiverpool	Lcom/synthesis/bridge/liverpool/bcore/entities/business/ItemTicketLiverpool;
/*      */     //   6	1058	7	ticketLiverpool	Lcom/synthesis/bridge/liverpool/bcore/entities/transactions/TicketLiverpool;
/*      */     //   14	1050	8	promoId	Ljava/lang/String;
/*      */     //   33	1031	9	totalPromo	Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   52	1012	10	promoDiscountableTotal	Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   65	999	11	j	Ljava/util/Iterator;
/*      */     //   74	990	12	applyChangeEmployeeDiscount	Z
/*      */     //   79	985	13	amountTentativeBenefit	Lcom/synthesis/bridge/bcore/util/DecimalNumber;
/*      */     //   158	906	14	terminalDao	Lcom/synthesis/bridge/bcore/daos/ITerminalDAO;
/*      */     //   167	897	15	isKiosko	Z
/*      */     // Exception table:
/*      */     //   from	to	target	type
/*      */     //   257	348	1003	ar/com/retailsolutions/promo/client/util/PromoClientException
/*      */     //   351	417	1003	ar/com/retailsolutions/promo/client/util/PromoClientException
/*      */     //   420	468	1003	ar/com/retailsolutions/promo/client/util/PromoClientException
/*      */     //   471	513	1003	ar/com/retailsolutions/promo/client/util/PromoClientException
/*      */     //   516	537	1003	ar/com/retailsolutions/promo/client/util/PromoClientException
/*      */     //   540	1000	1003	ar/com/retailsolutions/promo/client/util/PromoClientException
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private DecimalNumber getItemGrossPrice(ItemTicketLiverpool itemTicket) {
/*  805 */     if (itemTicket != null && itemTicket.getItem() != null) {
/*  806 */       ItemLiverpool itemLiverpool = (ItemLiverpool)itemTicket.getItem();
/*  807 */       if (itemLiverpool.isRequiredWeight()) {
/*  808 */         return itemTicket.getRegularUnitPrice().mul(itemTicket.getMagnitude());
/*      */       }
/*      */     } 
/*  811 */     return itemTicket.getRegularUnitPrice().mul(itemTicket.getQuantity());
/*      */   }
/*      */   
/*      */   private DecimalNumber getItemDiscounts(ItemTicketLiverpool itemTicket) {
/*  815 */     DecimalNumber totalDiscounts = itemTicket.getDiscountTotal().abs();
/*  816 */     DecimalNumber prorratedItemDiscounts = itemTicket.getProrratedTxDiscount().abs();
/*  817 */     DecimalNumber promoTotalDiscounts = itemTicket.getDiscountPromoTotal().abs();
/*  818 */     return totalDiscounts.add(prorratedItemDiscounts).add(promoTotalDiscounts);
/*      */   }
/*      */   
/*      */   private DecimalNumber getCurrentDiscount(IResponseLine responseLine) {
/*      */     try {
/*  823 */       return new DecimalNumber((String)responseLine.getAttributeValueByName("value"));
/*      */     }
/*  825 */     catch (PromoClientException e) {
/*  826 */       logger.error(e.getMessage(), (Throwable)e);
/*  827 */       return DecimalNumber.ZERO;
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private List processPaymentPlansSale(TicketLiverpool ticket, StoreLiverpoolOptions storeOptions, Context context, Map promoPaymentPlans) {
/*  839 */     if (promoPaymentPlans == null || promoPaymentPlans.isEmpty()) {
/*  840 */       return new ArrayList();
/*      */     }
/*  842 */     List items = ticket.getItemsWithoutAnnulled();
/*  843 */     List paymentPlansProcessed = new ArrayList();
/*  844 */     Iterator iterator = items.iterator();
/*      */     
/*  846 */     while (iterator.hasNext()) {
/*  847 */       ItemTicketLiverpool itemTicket = iterator.next();
/*      */       
/*  849 */       if (itemTicket.getPromoOptionSelected() != null) {
/*      */         
/*  851 */         Map mapItem = itemTicket.getPromoOptionSelected();
/*  852 */         Iterator itMapItem = mapItem.keySet().iterator();
/*      */         
/*  854 */         while (itMapItem.hasNext()) {
/*      */           
/*  856 */           String idPromo = String.valueOf(itMapItem.next());
/*  857 */           if (mapItem.containsKey(idPromo) && mapItem.get(idPromo) != null) {
/*      */             
/*  859 */             PromotionInfo promoInfo = (PromotionInfo)mapItem.get(idPromo);
/*      */             
/*  861 */             List promoIndicator = promoInfo.getPromotionIndicator();
/*  862 */             Iterator itPromoInd = promoIndicator.iterator();
/*      */             
/*  864 */             while (itPromoInd.hasNext()) {
/*  865 */               ValidatorPromo validatePromo = itPromoInd.next();
/*      */               
/*  867 */               String idPromoFind = validatePromo.getIdPromo();
/*  868 */               String seqPromoFind = validatePromo.getItemSeq();
/*  869 */               Iterator it2 = promoPaymentPlans.keySet().iterator();
/*      */               
/*  871 */               while (it2.hasNext()) {
/*  872 */                 String clave = String.valueOf(it2.next());
/*      */                 
/*  874 */                 if (idPromoFind.endsWith(clave))
/*      */                 {
/*  876 */                   if (promoPaymentPlans.containsKey(clave) && promoPaymentPlans.get(clave) != null) {
/*      */                     
/*  878 */                     List listBenefits = (List)promoPaymentPlans.get(clave);
/*  879 */                     Iterator paymentPlansIt = listBenefits.iterator();
/*  880 */                     Map plansMap = new HashMap();
/*      */                     
/*  882 */                     while (paymentPlansIt.hasNext()) {
/*      */                       
/*  884 */                       IBenefit benefit = paymentPlansIt.next();
/*      */                       
/*      */                       try {
/*  887 */                         String planID = "";
/*      */                         
/*  889 */                         String planName = "";
/*  890 */                         if (benefit.getAttributeValueByName("planName") != null) {
/*  891 */                           planName = benefit.getAttributeValueByName("planName").getValue();
/*      */                         }
/*      */ 
/*      */                         
/*  895 */                         String bankName = "";
/*  896 */                         if (benefit.getAttributeValueByName("bank") != null) {
/*  897 */                           bankName = benefit.getAttributeValueByName("bank").getValue();
/*      */                         }
/*      */ 
/*      */                         
/*  901 */                         String installments = "";
/*  902 */                         List installmentsList = new ArrayList();
/*  903 */                         if (benefit.getAttributeValueByName("installments") != null) {
/*  904 */                           installments = benefit.getAttributeValueByName("installments").getValue();
/*  905 */                           String[] installmentsArr = installments.split(",");
/*  906 */                           for (int i = 0; i < installmentsArr.length; i++) {
/*  907 */                             installmentsList.add(installmentsArr[i]);
/*      */                           }
/*      */                         } 
/*      */ 
/*      */                         
/*  912 */                         String tender = "";
/*  913 */                         if (benefit.getAttributeValueByName("tender") != null) {
/*  914 */                           tender = benefit.getAttributeValueByName("tender").getValue();
/*      */                         }
/*      */ 
/*      */                         
/*  918 */                         String prefixes = "";
/*      */                         try {
/*  920 */                           IAttribute prefixAtrr = benefit.getAttributeValueByName("prefix");
/*  921 */                           if (prefixAtrr != null) {
/*  922 */                             prefixes = prefixAtrr.getValue();
/*      */                           }
/*  924 */                         } catch (AttributeException e) {
/*  925 */                           logger.error(String.valueOf(e), (Throwable)e);
/*      */                         } 
/*      */                         
/*  928 */                         String excludedPrefixes = "";
/*      */                         
/*      */                         try {
/*  931 */                           IAttribute excludedPrefixAtrr = benefit.getAttributeValueByName("excludedPrefix");
/*  932 */                           if (excludedPrefixAtrr != null) {
/*  933 */                             excludedPrefixes = excludedPrefixAtrr.getValue();
/*      */                           }
/*  935 */                         } catch (AttributeException e) {
/*  936 */                           logger.error(String.valueOf(e), (Throwable)e);
/*      */                         } 
/*      */ 
/*      */                         
/*  940 */                         DecimalNumber minLimit = new DecimalNumber(DecimalNumber.ZERO);
/*      */                         
/*      */                         try {
/*  943 */                           IAttribute minLimitAttr = benefit.getAttributeValueByName("minLimit");
/*  944 */                           if (minLimitAttr != null) {
/*  945 */                             minLimit = new DecimalNumber(minLimitAttr.getValue());
/*      */                           }
/*  947 */                         } catch (AttributeException e) {
/*  948 */                           logger.error(String.valueOf(e), (Throwable)e);
/*      */                         } 
/*      */ 
/*      */                         
/*  952 */                         int planId = 0;
/*  953 */                         if (benefit.getAttributeValueByName("planId") != null)
/*      */                         {
/*  955 */                           planId = Integer.valueOf(benefit.getAttributeValueByName("planId").getValue()).intValue();
/*      */                         }
/*      */ 
/*      */                         
/*  959 */                         DecimalNumber baseAmount = DecimalNumber.ZERO;
/*  960 */                         if (benefit.getAttributeValueByName("baseAmount") != null)
/*      */                         {
/*  962 */                           baseAmount = new DecimalNumber(benefit.getAttributeValueByName("baseAmount").getValue());
/*      */                         }
/*      */ 
/*      */                         
/*  966 */                         String printerMsg = "";
/*  967 */                         if (benefit.getAttributeValueByName("printerMessage") != null && benefit
/*  968 */                           .getAttributeValueByName("printerMessage").getValue() != null) {
/*  969 */                           printerMsg = benefit.getAttributeValueByName("printerMessage").getValue();
/*  970 */                           printerMsg = printerMsg.toUpperCase();
/*      */                         } 
/*      */ 
/*      */                         
/*  974 */                         String displayMsg = "";
/*  975 */                         if (benefit.getAttributeValueByName("displayMessage") != null) {
/*  976 */                           displayMsg = benefit.getAttributeValueByName("displayMessage").getValue();
/*  977 */                           displayMsg = displayMsg.toUpperCase();
/*      */                         } 
/*      */ 
/*      */ 
/*      */                         
/*  982 */                         String accountPromo = "";
/*  983 */                         if (benefit.getAttributeValueByName("account") != null) {
/*  984 */                           accountPromo = benefit.getAttributeValueByName("account").getValue();
/*      */                         }
/*  986 */                         String tlogMsg = "";
/*  987 */                         if (benefit.getAttributeValueByName("TLOGMessage") != null) {
/*  988 */                           tlogMsg = benefit.getAttributeValueByName("TLOGMessage").getValue();
/*      */                         }
/*      */                         
/*  991 */                         if (!Util.isAllowedPromoId(context, planId) && 
/*  992 */                           !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND) && 
/*  993 */                           displayMsg.indexOf("PAGUE HASTA") < 0 && printerMsg
/*  994 */                           .indexOf("PAGUE EN") < 0 && displayMsg
/*  995 */                           .indexOf("PAGOS FIJOS") < 0) {
/*      */ 
/*      */ 
/*      */                           
/*  999 */                           String diferido = "Diferido";
/* 1000 */                           if (storeOptions != null && storeOptions.getPaymentPlanPresDif() != null) {
/* 1001 */                             diferido = storeOptions.getPaymentPlanPresDif();
/*      */                           }
/* 1003 */                           if (!accountPromo.equals(diferido)) {
/*      */                             continue;
/*      */                           }
/*      */                         } 
/*      */ 
/*      */ 
/*      */                         
/* 1010 */                         if (Util.validateTender(tender)) {
/* 1011 */                           List planSkipMis = Util.planSkipMis(context, planId, installments);
/* 1012 */                           if (planSkipMis != null && planSkipMis.size() != 0) {
/*      */                             
/* 1014 */                             String cuota = planSkipMis.get(0);
/*      */                             
/* 1016 */                             String skip = planSkipMis.get(1);
/*      */                             
/* 1018 */                             Calendar calendar = Calendar.getInstance();
/* 1019 */                             int monthInt = calendar.get(2) + 1;
/* 1020 */                             int monthSkip = monthInt + Integer.parseInt(skip);
/* 1021 */                             if (monthSkip > 12) {
/* 1022 */                               monthSkip -= 12;
/*      */                             }
/*      */                             
/* 1025 */                             String month = Date2StringUtil.getMonthEsp(monthSkip).toUpperCase();
/* 1026 */                             logger.debug("planName del Mapa: " + planName + " paymentplanid:" + planId + " installments:" + installments);
/* 1027 */                             planName = Util.generatePrinterMsg(month, cuota);
/* 1028 */                             printerMsg = Util.generatePrinterMsg(month, cuota);
/* 1029 */                             logger.debug("planName Modificado: " + planName + " planID: " + planID + installments + " Cuouta: " + cuota + " SKIP: " + skip);
/*      */                           } 
/*      */                         } 
/*      */                         
/* 1033 */                         String planBankKey = planName + " " + bankName;
/*      */                         
/* 1035 */                         PaymentPlanBenefitDataLiverpool plan = new PaymentPlanBenefitDataLiverpool();
/*      */                         
/* 1037 */                         plan.setPlanId(new Integer(planId));
/* 1038 */                         plan.setTender(tender);
/* 1039 */                         plan.setPrefixes(prefixes);
/* 1040 */                         plan.setExcludedPrefixes(excludedPrefixes);
/* 1041 */                         plan.setAccount(accountPromo);
/* 1042 */                         plan.setDisplayMessage(displayMsg);
/* 1043 */                         plan.setInstallments(installments);
/* 1044 */                         plan.setMinLimit(minLimit.toString());
/* 1045 */                         plan.setPlanName(planName);
/* 1046 */                         plan.setAppliedLines(benefit.getAppliedLines());
/* 1047 */                         plan.setPrinterMsg(printerMsg);
/* 1048 */                         plan.setTlogMsg(tlogMsg);
/* 1049 */                         plan.setBank(bankName);
/* 1050 */                         plan.setFinancingPlan(Boolean.valueOf(isFinancingPlans(tlogMsg)));
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */                         
/* 1059 */                         PaymentPlanProcessedLiverpool paymentPlanLiverpool = (PaymentPlanProcessedLiverpool)plansMap.get(planBankKey);
/*      */                         
/* 1061 */                         if (paymentPlanLiverpool != null) {
/*      */ 
/*      */                           
/* 1064 */                           Iterator iApply = benefit.getAppliedLines().iterator();
/* 1065 */                           while (iApply.hasNext()) {
/* 1066 */                             IResponseLine apply = iApply.next();
/* 1067 */                             Integer seq = new Integer(apply.getSequence());
/* 1068 */                             if (!paymentPlanLiverpool.getSequences().contains(seq)) {
/* 1069 */                               DecimalNumber acumBaseAmount = paymentPlanLiverpool.getBaseAmount();
/* 1070 */                               DecimalNumber xprice = DecimalNumber.ZERO;
/* 1071 */                               if (apply.getAttributeValueByName("xprice") != null)
/*      */                               {
/* 1073 */                                 xprice = new DecimalNumber(apply.getAttributeValueByName("xprice").toString());
/*      */                               }
/* 1075 */                               acumBaseAmount = acumBaseAmount.add(xprice);
/* 1076 */                               paymentPlanLiverpool.setBaseAmount(acumBaseAmount);
/* 1077 */                               ItemTicketLiverpool itemTicket2 = (ItemTicketLiverpool)ticket.getItemTicket(seq.intValue());
/* 1078 */                               if (itemTicket2 != null && plan != null && itemTicket2.getPromoOptionSelected() != null && seqPromoFind.indexOf(seq.toString()) >= 0 && itemTicket2
/*      */                                 
/* 1080 */                                 .getPromoSequence() == itemTicket.getPromoSequence()) {
/* 1081 */                                 processItemPaymentPlans(itemTicket2, plan);
/* 1082 */                                 validatePlan(context, ticket, plan, itemTicket2);
/*      */                               } 
/*      */                             } 
/*      */                           } 
/*      */                           
/* 1087 */                           paymentPlanLiverpool.getPaymentPlanBenefits().add(plan);
/* 1088 */                           paymentPlanLiverpool.setBankName(bankName);
/*      */ 
/*      */                           
/* 1091 */                           Iterator insIt = installmentsList.iterator();
/* 1092 */                           while (insIt.hasNext()) {
/* 1093 */                             String installment = insIt.next();
/* 1094 */                             if (!paymentPlanLiverpool.getInstallments().contains(installment)) {
/* 1095 */                               paymentPlanLiverpool.getInstallments().add(installment);
/*      */                             }
/*      */                           } 
/*      */                           continue;
/*      */                         } 
/* 1100 */                         paymentPlanLiverpool = new PaymentPlanProcessedLiverpool();
/* 1101 */                         paymentPlanLiverpool.setBankName(bankName);
/* 1102 */                         paymentPlanLiverpool.setInstallments(installmentsList);
/* 1103 */                         paymentPlanLiverpool.setBaseAmount(baseAmount);
/* 1104 */                         paymentPlanLiverpool.setPlanName(planName);
/* 1105 */                         paymentPlanLiverpool.setMinLimit(minLimit);
/* 1106 */                         String descriptor = planName + " " + bankName;
/* 1107 */                         paymentPlanLiverpool.setDescriptor(descriptor);
/*      */                         
/* 1109 */                         paymentPlanLiverpool.getPaymentPlanBenefits().add(plan);
/*      */ 
/*      */                         
/* 1112 */                         for (Iterator it = benefit.getAppliedLines().iterator(); it.hasNext(); ) {
/* 1113 */                           IResponseLine apply = it.next();
/* 1114 */                           Integer seq = new Integer(apply.getSequence());
/* 1115 */                           paymentPlanLiverpool.getSequences().add(seq);
/* 1116 */                           ItemTicketLiverpool itemTicket2 = (ItemTicketLiverpool)ticket.getItemTicket(seq.intValue());
/* 1117 */                           if (itemTicket2 != null && plan != null && itemTicket2.getPromoOptionSelected() != null && seqPromoFind
/* 1118 */                             .indexOf(seq.toString()) >= 0 && itemTicket2
/*      */                             
/* 1120 */                             .getPromoSequence() == itemTicket.getPromoSequence()) {
/* 1121 */                             processItemPaymentPlans(itemTicket2, plan);
/* 1122 */                             validatePlan(context, ticket, plan, itemTicket2);
/*      */                           } 
/*      */                         } 
/*      */                         
/* 1126 */                         plansMap.put(planBankKey, paymentPlanLiverpool);
/*      */                       
/*      */                       }
/* 1129 */                       catch (PromoClientException e) {
/* 1130 */                         throw BcBusinessExceptionFactory.create(51040);
/*      */                       } 
/*      */                     } 
/*      */ 
/*      */                     
/* 1135 */                     Collection plans = plansMap.values();
/* 1136 */                     paymentPlansProcessed = orderByGroup(plans);
/*      */                   } 
/*      */                 }
/*      */               } 
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/*      */     } 
/*      */     
/* 1146 */     return paymentPlansProcessed;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private List orderByGroup(Collection plans) {
/* 1156 */     List finalPaymentPlansList = new ArrayList();
/* 1157 */     List dilisaPaymentPlans = new ArrayList();
/* 1158 */     List externasPaymentPlans = new ArrayList();
/* 1159 */     List pagosFijosPaymentPlans = new ArrayList();
/* 1160 */     List otherPaymentPlans = new ArrayList();
/*      */     
/* 1162 */     Iterator plansIt = plans.iterator();
/* 1163 */     while (plansIt.hasNext()) {
/* 1164 */       PaymentPlanProcessedLiverpool pp = plansIt.next();
/* 1165 */       if (pp.getPlanName() != null && pp.getPlanName().indexOf("PAGOS FIJOS") > 0) {
/* 1166 */         pagosFijosPaymentPlans.add(pp); continue;
/* 1167 */       }  if (pp.getBankName().equals("DILISA")) {
/* 1168 */         dilisaPaymentPlans.add(pp); continue;
/* 1169 */       }  if (pp.getBankName().equals("EXTERNAS PARTICIPANTES")) {
/* 1170 */         externasPaymentPlans.add(pp); continue;
/*      */       } 
/* 1172 */       otherPaymentPlans.add(pp);
/*      */     } 
/*      */ 
/*      */     
/* 1176 */     finalPaymentPlansList.addAll(dilisaPaymentPlans);
/* 1177 */     finalPaymentPlansList.addAll(externasPaymentPlans);
/* 1178 */     finalPaymentPlansList.addAll(otherPaymentPlans);
/* 1179 */     finalPaymentPlansList.addAll(pagosFijosPaymentPlans);
/*      */     
/* 1181 */     return finalPaymentPlansList;
/*      */   }
/*      */ 
/*      */   
/*      */   protected void evaluateParticipantsList(IPromotion promotion, TicketLiverpool ticket, Boolean tentative, Context context) {
/* 1186 */     List conditionParticipants = promotion.getConditionParticipants();
/* 1187 */     List benefits = promotion.getBenefits();
/* 1188 */     Iterator i = conditionParticipants.iterator();
/* 1189 */     while (i.hasNext()) {
/*      */       
/* 1191 */       IResponseLine line = i.next();
/* 1192 */       String lineType = line.getLineType();
/*      */       
/* 1194 */       if (lineType.equalsIgnoreCase("coupon")) {
/*      */ 
/*      */         
/* 1197 */         int sequence = line.getSequence();
/* 1198 */         List crmRenditionEnabledCoupons = ticket.getCrmRenditionCoupons();
/* 1199 */         if (crmRenditionEnabledCoupons != null && crmRenditionEnabledCoupons.size() > 0) {
/* 1200 */           for (Iterator it = crmRenditionEnabledCoupons.iterator(); it.hasNext(); ) {
/* 1201 */             CrmCouponDilisa crmCouponDilisa = it.next();
/* 1202 */             if (crmCouponDilisa.getPromoSequence() == sequence) {
/* 1203 */               crmCouponDilisa.setConsumed(true);
/*      */               
/*      */               break;
/*      */             } 
/*      */           } 
/*      */         }
/* 1209 */         if (tentative != null && tentative.booleanValue()) {
/*      */           try {
/* 1211 */             String id = (String)line.getAttributeValueByName("id");
/*      */             
/* 1213 */             List crmLoyaltyRenditionCoupons = ticket.getCrmLoyaltyRenditionCoupons();
/*      */             
/* 1215 */             if (crmLoyaltyRenditionCoupons != null && crmLoyaltyRenditionCoupons.size() > 0) {
/* 1216 */               for (Iterator it = crmLoyaltyRenditionCoupons.iterator(); it.hasNext(); ) {
/* 1217 */                 CrmCouponLoyalty crmLoyaltyCoupon = it.next();
/* 1218 */                 if (id.equalsIgnoreCase(crmLoyaltyCoupon.getProductNumber())) {
/* 1219 */                   crmLoyaltyCoupon.setTentative(tentative.booleanValue());
/*      */                   
/*      */                   break;
/*      */                 } 
/*      */               } 
/*      */             }
/* 1225 */             List crmSiebelRenditionCoupons = ticket.getCrmSiebelRenditionCoupons();
/*      */             
/* 1227 */             if (crmSiebelRenditionCoupons != null && crmSiebelRenditionCoupons.size() > 0) {
/* 1228 */               for (Iterator it = crmSiebelRenditionCoupons.iterator(); it.hasNext(); ) {
/* 1229 */                 CrmCouponSiebel crmSiebelCoupon = it.next();
/* 1230 */                 if (id.equalsIgnoreCase(crmSiebelCoupon.getIdOferta())) {
/* 1231 */                   crmSiebelCoupon.setTentative(tentative.booleanValue());
/*      */                   break;
/*      */                 } 
/*      */               } 
/*      */             }
/* 1236 */           } catch (PromoClientException e) {
/* 1237 */             logger.error("Error PromoClientException: " + e, (Throwable)e);
/*      */           } 
/*      */         }
/* 1240 */       } else if (lineType.equalsIgnoreCase("event") && (tentative == null || 
/* 1241 */         !tentative.booleanValue())) {
/*      */ 
/*      */         
/*      */         try {
/* 1245 */           String id = (String)line.getAttributeValueByName("id");
/* 1246 */           SuggestedParticipants suggestedParticipants = new SuggestedParticipants(id, benefits);
/* 1247 */           ticket.addSuggestedParticipantsEvents(suggestedParticipants);
/*      */         }
/* 1249 */         catch (PromoClientException e) {
/* 1250 */           logger.error("Error getAttributeValueByName id suggestedPromo:" + e, (Throwable)e);
/*      */         } 
/*      */       } 
/* 1253 */       clearFlagGravity(line, context);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addLoyaltyBenefit(IBenefit benefit, Ticket ticket, IPromotion promotion, String idPromotion, ItemTicketLiverpool itemTicketLiverpool) {
/* 1268 */     if (((TicketLiverpool)ticket).isEmployeeTransaction()) {
/*      */       return;
/*      */     }
/*      */     
/* 1272 */     Iterator j = benefit.getAppliedLines().iterator();
/* 1273 */     while (j.hasNext()) {
/* 1274 */       IResponseLine responseLine = j.next();
/* 1275 */       ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)ticket.getItemTicket(responseLine.getSequence());
/* 1276 */       if (itemTicket != null && 
/* 1277 */         itemTicket.getPromoOptionSelected() != null && itemTicket.getPromoSequence() == itemTicketLiverpool.getPromoSequence() && 
/* 1278 */         PromoUtilLiverpool.isValidBenefit(itemTicket, promotion.getId(), String.valueOf(responseLine.getSequence()))) {
/*      */         try {
/* 1280 */           if (!PromoUtilLiverpool.containsItemBenefit(itemTicket.getLoyaltyBenefits(), idPromotion, benefit
/* 1281 */               .getAttributeValueByName("displayMessage").toString())) {
/* 1282 */             itemTicket.getLoyaltyBenefits().add(benefit);
/*      */           }
/* 1284 */         } catch (PromoClientException e) {
/* 1285 */           logger.error("Error e: " + e);
/*      */         } 
/*      */       }
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processItemPaymentPlans(ItemTicketLiverpool itemTicket, PaymentPlanBenefitDataLiverpool ppBenefitToEvaluate) {
/* 1300 */     if (itemTicket.isAnnulled() || itemTicket.getAnnulledBy() != null) {
/*      */       return;
/*      */     }
/*      */     
/* 1304 */     PaymentPlanBenefitDataLiverpool newPlan = new PaymentPlanBenefitDataLiverpool();
/*      */ 
/*      */ 
/*      */     
/*      */     try {
/* 1309 */       BeanUtils.copyProperties(newPlan, ppBenefitToEvaluate);
/* 1310 */     } catch (Exception e) {
/* 1311 */       logger.error(e.getMessage());
/*      */     } 
/*      */     
/* 1314 */     if (newPlan.getPlanId().intValue() != 0) {
/*      */       
/* 1316 */       String newPlanKey = newPlan.getPrinterMsg();
/*      */       
/* 1318 */       Map plansItMap = itemTicket.getPlansItMap();
/* 1319 */       PaymentPlanProcessedLiverpool paymentPlan = (PaymentPlanProcessedLiverpool)plansItMap.get(newPlanKey);
/*      */       
/* 1321 */       String[] newPlanInstallments = newPlan.getInstallments().split(",");
/* 1322 */       if (paymentPlan == null) {
/*      */         
/* 1324 */         if (isFinancingPlans(newPlan)) {
/* 1325 */           paymentPlan = updatePaymentPlan(newPlan, paymentPlan, ppBenefitToEvaluate);
/*      */         } else {
/* 1327 */           List installmentsList = new ArrayList();
/* 1328 */           for (int i = 0; i < newPlanInstallments.length; i++) {
/* 1329 */             String newInstallment = newPlanInstallments[i];
/* 1330 */             installmentsList.add(newInstallment);
/*      */           } 
/*      */           
/* 1333 */           paymentPlan = new PaymentPlanProcessedLiverpool();
/* 1334 */           paymentPlan.getPaymentPlanBenefits().add(newPlan);
/* 1335 */           paymentPlan.setInstallments(installmentsList);
/* 1336 */           paymentPlan.setBankName(ppBenefitToEvaluate.getBank());
/*      */         } 
/*      */         
/* 1339 */         plansItMap.put(newPlanKey, paymentPlan);
/*      */       } else {
/*      */         
/* 1342 */         Iterator plans = paymentPlan.getPaymentPlanBenefits().iterator();
/* 1343 */         while (plans.hasNext()) {
/* 1344 */           PaymentPlanBenefitDataLiverpool plan = plans.next();
/*      */ 
/*      */           
/* 1347 */           for (int i = 0; i < newPlanInstallments.length; i++) {
/* 1348 */             String newInstallment = newPlanInstallments[i];
/* 1349 */             if (!paymentPlan.getInstallments().contains(newInstallment)) {
/* 1350 */               String installments = plan.getInstallments() + "," + newPlan.getInstallments();
/* 1351 */               plan.setInstallments(installments);
/* 1352 */               paymentPlan.getInstallments().add(newInstallment);
/* 1353 */               paymentPlan.setBankName(ppBenefitToEvaluate.getBank());
/*      */             } 
/*      */           } 
/*      */         } 
/*      */       } 
/* 1358 */       itemTicket.setPlansItMap(plansItMap);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected void addCouponMonetaryBenefit(IBenefit benefit, Ticket ticket, IPromotion promotion, Context context) {
/* 1371 */     Iterator j = benefit.getAppliedLines().iterator();
/* 1372 */     DecimalNumber totalCouponDiscount = DecimalNumber.ZERO;
/* 1373 */     while (j.hasNext()) {
/* 1374 */       IResponseLine responseLine = j.next();
/* 1375 */       ItemTicket itemTicket = ticket.getItemTicket(responseLine.getSequence());
/*      */       
/* 1377 */       if (itemTicket != null) {
/*      */         
/* 1379 */         setRedeemCouponBidirectionalAssociation(ticket, promotion, itemTicket);
/*      */         try {
/* 1381 */           String value = (String)responseLine.getAttributeValueByName("value");
/*      */           
/* 1383 */           DecimalNumber couponDiscount = new DecimalNumber(value);
/* 1384 */           if ((itemTicket.isReturned() && itemTicket.isVoiding()) || (!itemTicket.isReturned() && !itemTicket.isVoiding()))
/*      */           {
/* 1386 */             couponDiscount = couponDiscount.negate();
/*      */           }
/* 1388 */           itemTicket.setDiscountCouponsTotal(couponDiscount);
/* 1389 */           totalCouponDiscount = totalCouponDiscount.add(couponDiscount);
/* 1390 */         } catch (PromoClientException e) {
/* 1391 */           logger.error(e.getMessage(), (Throwable)e);
/*      */         } 
/*      */       } 
/*      */     } 
/* 1395 */     addMonetaryBenefit(benefit, ticket, promotion, context);
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected DecimalNumber calculateBaseAmountWithTaxes(Ticket ticket, IBenefit benefit) {
/* 1407 */     DecimalNumber baseAmountWithTaxes = DecimalNumber.ZERO;
/*      */     
/* 1409 */     Iterator appliedItems = benefit.getAppliedLines().iterator();
/*      */     
/* 1411 */     while (appliedItems.hasNext()) {
/*      */       
/* 1413 */       IResponseLine responseLine = appliedItems.next();
/*      */ 
/*      */ 
/*      */ 
/*      */       
/*      */       try {
/* 1419 */         ItemTicket itemTicket = ticket.getItemTicket(responseLine.getSequence());
/*      */         
/* 1421 */         if (itemTicket != null) {
/* 1422 */           DecimalNumber qty = new DecimalNumber((String)responseLine.getAttributeValueByName("qty"));
/* 1423 */           DecimalNumber xprice = new DecimalNumber((String)responseLine.getAttributeValueByName("xprice"));
/* 1424 */           DiscountCalculationData tcd = new DiscountCalculationData();
/* 1425 */           tcd = DiscountTaxesUtils.calculateDiscountTaxes(itemTicket, xprice, false);
/* 1426 */           DecimalNumber perceptions = itemTicket.getTotalPerceptions().div(itemTicket.getQuantity()).mul(qty).newScale();
/* 1427 */           baseAmountWithTaxes = baseAmountWithTaxes.add(tcd.grossAmount).add(perceptions);
/*      */         } 
/* 1429 */       } catch (Exception e) {
/* 1430 */         logger.error(e.getMessage(), e);
/*      */       } 
/*      */     } 
/* 1433 */     return baseAmountWithTaxes;
/*      */   }
/*      */ 
/*      */   
/*      */   private void validatePlan(Context context, TicketLiverpool ticket, PaymentPlanBenefitDataLiverpool plan, ItemTicketLiverpool itemTicket) {
/*      */     try {
/* 1439 */       if ((ticket != null && !ticket.getType().is(TransactionSubtype.SALE)) || !context.getBoolean("saveItemsPlans", Boolean.FALSE).booleanValue()) {
/*      */         return;
/*      */       }
/*      */       
/* 1443 */       if (!plan.getTlogMsg().equals("PAGOS FIJOS") && plan.getPlanId().intValue() > 0) {
/* 1444 */         List itemPlans = new ArrayList();
/* 1445 */         ItemOriginalPlans itemPlan = new ItemOriginalPlans();
/* 1446 */         itemPlan.setItem(itemTicket.getBarcode());
/* 1447 */         itemPlan.setInstallments(plan.getInstallments());
/* 1448 */         itemPlan.setPlanId(plan.getPlanId());
/* 1449 */         itemPlan.setTender(plan.getTender());
/* 1450 */         itemPlan.setTlogMessage(plan.getTlogMsg());
/* 1451 */         if (ticket.getItemOriginalPlans() == null) {
/* 1452 */           itemPlans.add(itemPlan);
/* 1453 */           ticket.setItemOriginalPlans(itemPlans);
/*      */         } else {
/* 1455 */           boolean encontrado = false;
/* 1456 */           ItemOriginalPlans itemOriginalPlan = null;
/* 1457 */           for (int i = 0; i < ticket.getItemOriginalPlans().size(); i++) {
/* 1458 */             itemOriginalPlan = ticket.getItemOriginalPlans().get(i);
/* 1459 */             if (itemPlan.getItem().equals(itemOriginalPlan.getItem()) && itemPlan
/* 1460 */               .getInstallments().equals(itemOriginalPlan.getInstallments()) && itemPlan
/* 1461 */               .getTlogMessage().equals(itemOriginalPlan.getTlogMessage()) && itemPlan
/* 1462 */               .getTender().equals(itemOriginalPlan.getTender())) {
/* 1463 */               encontrado = true;
/*      */               break;
/*      */             } 
/*      */           } 
/* 1467 */           if (!encontrado) {
/* 1468 */             itemPlans = ticket.getItemOriginalPlans();
/* 1469 */             itemPlans.add(itemPlan);
/* 1470 */             ticket.setItemOriginalPlans(itemPlans);
/*      */           } 
/*      */         } 
/*      */       } 
/* 1474 */     } catch (Exception e) {
/* 1475 */       logger.error("Error validatePlan:" + e.getMessage(), e);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   protected boolean validateTentativeBenefits(IPromotion promotion) {
/* 1486 */     Iterator i = promotion.getBenefits().iterator();
/* 1487 */     while (i.hasNext()) {
/* 1488 */       IBenefit benefit = i.next();
/* 1489 */       if (benefit.getBenefitType().equals("TentativeBenefit")) {
/* 1490 */         return true;
/*      */       }
/*      */     } 
/* 1493 */     return false;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void processBenefitsExtends(Ticket ticket, IBenefit benefit, StoreLiverpoolOptions so) throws PromoClientException {
/* 1505 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)ticket;
/*      */ 
/*      */     
/* 1508 */     if (benefit.getBenefitType().equals("PaymentPlanBenefit") && benefit
/* 1509 */       .getAttributeValueByName("account") != null && benefit
/* 1510 */       .getAttributeValueByName("baseAmount") != null && benefit
/* 1511 */       .getAttributeValueByName("printerMessage") != null && benefit
/* 1512 */       .getAttributeValueByName("printerMessage").getValue().equals("LIVXTEND") && benefit
/* 1513 */       .getAttributeValueByName("displayMessage") != null && benefit
/* 1514 */       .getAttributeValueByName("displayMessage").getValue().equals("LIVXTEND")) {
/*      */       
/* 1516 */       String account = benefit.getAttributeValueByName("account").getValue();
/*      */       
/* 1518 */       DecimalNumber amount = DecimalNumber.ZERO;
/* 1519 */       ItemTicketLiverpool itemTicket = ticket.getNotAnnulledItems().get(0);
/* 1520 */       ItemLiverpool item = (ItemLiverpool)itemTicket.getItem();
/* 1521 */       DecimalNumber baseAmount = item.getPrice();
/* 1522 */       String porcentajeFinal = null;
/*      */       
/* 1524 */       List porcentXtend = so.getLiverpoolXtend();
/* 1525 */       if (porcentXtend == null || porcentXtend.isEmpty()) {
/* 1526 */         throw BcBusinessExceptionFactory.create(11718);
/*      */       }
/* 1528 */       Iterator it = porcentXtend.iterator();
/*      */       
/* 1530 */       while (it.hasNext()) {
/* 1531 */         ItemsExtend porcentajesxtend = it.next();
/* 1532 */         String[] skus = porcentajesxtend.getSku().split(",");
/*      */ 
/*      */         
/* 1535 */         for (int j = 0; j < skus.length; j++) {
/* 1536 */           String currentSku = skus[j].trim();
/*      */           
/* 1538 */           if (item.getInternalCode().equals(currentSku)) {
/*      */ 
/*      */             
/* 1541 */             porcentajeFinal = porcentajesxtend.getPorcentaje();
/*      */             break;
/*      */           } 
/*      */         } 
/*      */       } 
/* 1546 */       int installments = Integer.parseInt(benefit.getAttributeValueByName("installments").getValue());
/*      */       
/* 1548 */       if (porcentajeFinal != null) {
/* 1549 */         if (account.equals("ExtendP1")) {
/* 1550 */           DecimalNumber Msi = (new DecimalNumber(amount)).div(new DecimalNumber(installments));
/* 1551 */           logger.debug("msi" + Msi);
/* 1552 */           ticketLiverpool.setInterestXtend(Msi.toString());
/* 1553 */           amount = baseAmount.mul(new DecimalNumber(porcentajeFinal)).div(DecimalNumber.HUNDRED).newScale(2, 4);
/* 1554 */           itemTicket.setPrinterMsgExtends("$" + FormatUtilsLiverpool.formatDec(amount, null) + " a " + installments + " msi + $" + 
/* 1555 */               FormatUtilsLiverpool.formatDec(baseAmount.sub(amount), null) + " mes " + (installments + 1) + " pago final");
/* 1556 */           benefit.getAttributeValueByName("bank").setValue("Dilisa/LPC");
/*      */         
/*      */         }
/* 1559 */         else if (account.equals("ExtendP2")) {
/* 1560 */           amount = baseAmount.mul(new DecimalNumber(porcentajeFinal)).div(DecimalNumber.HUNDRED).newScale(2, 4);
/* 1561 */           amount = baseAmount.sub(amount);
/* 1562 */           benefit.getAttributeValueByName("planName").setValue("PAGO FINAL MES " + installments);
/* 1563 */           benefit.getAttributeValueByName("bank").setValue("");
/*      */         } 
/*      */       } else {
/* 1566 */         throw BcBusinessExceptionFactory.create(11713);
/*      */       } 
/*      */       
/* 1569 */       benefit.getAttributeValueByName("baseAmount").setValue(amount.toString());
/*      */ 
/*      */       
/* 1572 */       ticket.getPromoPaymentPlans().add(benefit);
/*      */     } 
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   public void clearFlagGravity(IResponseLine line, Context context) {
/* 1580 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 1581 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/* 1582 */     boolean isConsumed = true;
/* 1583 */     if (slo != null && slo.isLoyaltyGRAVTY() && ticketLiverpool != null && ticketLiverpool.isGravty()) {
/* 1584 */       List crmRenditionEnabledCoupons = ticketLiverpool.getCrmRenditionCoupons();
/* 1585 */       if (crmRenditionEnabledCoupons != null && crmRenditionEnabledCoupons.size() > 0) {
/* 1586 */         for (Iterator it = crmRenditionEnabledCoupons.iterator(); it.hasNext(); ) {
/* 1587 */           CrmCouponDilisa crmCouponDilisa = it.next();
/* 1588 */           if (crmCouponDilisa != null && !crmCouponDilisa.isConsumed() && crmCouponDilisa.getCouponId() != null && crmCouponDilisa
/* 1589 */             .getCouponId().equals(ticketLiverpool.getCouponGravtyOffer())) {
/* 1590 */             isConsumed = false;
/*      */             break;
/*      */           } 
/*      */         } 
/*      */       }
/* 1595 */       if (ticketLiverpool.getItems() != null && ticketLiverpool.getItems().size() > 0 && !isConsumed) {
/* 1596 */         Iterator it = ticketLiverpool.getItems().iterator();
/* 1597 */         while (it.hasNext()) {
/* 1598 */           ItemTicketLiverpool itemTicketLiverpool = it.next();
/* 1599 */           if (itemTicketLiverpool.isColorLinesGravity()) {
/* 1600 */             itemTicketLiverpool.setColorLinesGravity(false);
/*      */           }
/*      */         } 
/*      */         
/* 1604 */         OperatorSession session = (OperatorSession)context.get("session");
/* 1605 */         session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*      */       } 
/*      */     } 
/*      */   }
/*      */ 
/*      */   
/*      */   private boolean isFinancingPlans(PaymentPlanBenefitDataLiverpool paymentPlan) {
/* 1612 */     if (paymentPlan == null) {
/* 1613 */       return false;
/*      */     }
/*      */     
/* 1616 */     return paymentPlan.getTlogMsg().equals("LEALTAD");
/*      */   }
/*      */   
/*      */   private boolean isFinancingPlans(String tlogMsg) {
/* 1620 */     if (tlogMsg == null) {
/* 1621 */       return false;
/*      */     }
/*      */     
/* 1624 */     return tlogMsg.equals("LEALTAD");
/*      */   }
/*      */ 
/*      */ 
/*      */   
/*      */   private PaymentPlanProcessedLiverpool updatePaymentPlan(PaymentPlanBenefitDataLiverpool newPlan, PaymentPlanProcessedLiverpool paymentPlan, PaymentPlanBenefitDataLiverpool ppBenefitToEvaluate) {
/* 1630 */     String[] newPlanInstallments = newPlan.getInstallments().split(",");
/*      */     
/* 1632 */     List installments = new ArrayList(Arrays.asList((Object[])newPlanInstallments));
/*      */     
/* 1634 */     paymentPlan = new PaymentPlanProcessedLiverpool();
/* 1635 */     paymentPlan.setInstallments(installments);
/* 1636 */     paymentPlan.setBankName(ppBenefitToEvaluate.getBank());
/* 1637 */     paymentPlan.setTlogMessage(newPlan.getTlogMsg());
/* 1638 */     paymentPlan.setFinancingPlan(Boolean.valueOf(isFinancingPlans(ppBenefitToEvaluate)));
/*      */     
/* 1640 */     newPlan.setFinancingPlan(Boolean.valueOf(isFinancingPlans(ppBenefitToEvaluate)));
/* 1641 */     paymentPlan.getPaymentPlanBenefits().add(newPlan);
/* 1642 */     return paymentPlan;
/*      */   }
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */ 
/*      */   
/*      */   private void addBenefitTradeIn(TicketLiverpool ticket) {
/* 1654 */     Iterator i = ticket.getItemsWithoutAnnulled().iterator();
/* 1655 */     while (i.hasNext()) {
/* 1656 */       ItemTicketLiverpool itemTicketLiverpool = i.next();
/* 1657 */       ItemLiverpool itemLiverpool = (ItemLiverpool)itemTicketLiverpool.getItem();
/*      */       
/* 1659 */       if (itemLiverpool != null && itemLiverpool
/* 1660 */         .isSkuCommodity() && ticket
/* 1661 */         .getTradeIn() != null) {
/*      */ 
/*      */         
/* 1664 */         DecimalNumber promoDiscount = ticket.getTradeIn().getAmount().negate();
/*      */         
/* 1666 */         DecimalNumber totalPromo = (ticket.getPromoDiscountTotal() != null) ? ticket.getPromoDiscountTotal() : DecimalNumber.ZERO;
/*      */ 
/*      */         
/* 1669 */         DecimalNumber promoDiscountableTotal = (ticket.getPromoDiscountTotal() != null) ? ticket.getPromoDiscountableTotal() : DecimalNumber.ZERO;
/*      */         
/* 1671 */         itemTicketLiverpool.setDiscountPromoTotal(itemTicketLiverpool.getDiscountPromoTotal().add(promoDiscount));
/*      */         
/* 1673 */         totalPromo = totalPromo.add(promoDiscount);
/* 1674 */         if (!itemTicketLiverpool.getItem().getDiscountsNotAllowed().booleanValue()) {
/* 1675 */           promoDiscountableTotal = promoDiscountableTotal.add(promoDiscount);
/*      */         }
/*      */         
/* 1678 */         if (itemTicketLiverpool.getPromocionesTemporales() == null) {
/* 1679 */           itemTicketLiverpool.setPromocionesTemporales(new ArrayList());
/*      */         }
/* 1681 */         ItemBenefitLiverpool itemBenefitLiverpool = new ItemBenefitLiverpool();
/* 1682 */         itemBenefitLiverpool.setPrinterMessage(Messages.get("label.promo.printer.message"));
/* 1683 */         itemBenefitLiverpool.setValue(ticket.getTradeIn().getAmount());
/* 1684 */         itemBenefitLiverpool.setTlogMessage("");
/* 1685 */         itemTicketLiverpool.getPromocionesTemporales().add(itemBenefitLiverpool);
/*      */         
/* 1687 */         ticket.setPromoDiscountTotal(totalPromo.isNegative() ? totalPromo : totalPromo.negate());
/* 1688 */         ticket.setPromoDiscountableTotal(promoDiscountableTotal);
/*      */         break;
/*      */       } 
/*      */     } 
/*      */   }
/*      */   public void findPromoSingle(List promoOptions, List items, Context context) {
/* 1694 */     Iterator itemsIterator = items.iterator();
/*      */ 
/*      */     
/* 1697 */     while (itemsIterator.hasNext()) {
/* 1698 */       ItemTicketLiverpool item = itemsIterator.next();
/* 1699 */       int cont = 0;
/* 1700 */       if (item.getPromoOptionSelected() != null) {
/*      */         
/* 1702 */         Iterator it = promoOptions.iterator();
/* 1703 */         while (it.hasNext()) {
/* 1704 */           IOption promoOption = it.next();
/* 1705 */           Iterator i = promoOption.getPromotions().iterator();
/* 1706 */           while (i.hasNext()) {
/* 1707 */             IPromotion promotion = i.next();
/* 1708 */             List benefits = promotion.getBenefits();
/* 1709 */             Iterator iBenefit = benefits.iterator();
/* 1710 */             int sizeBenefit = benefits.size();
/* 1711 */             int match = 0;
/* 1712 */             while (iBenefit.hasNext()) {
/* 1713 */               IBenefit benefit = iBenefit.next();
/* 1714 */               Iterator j = benefit.getAppliedLines().iterator();
/* 1715 */               while (j.hasNext()) {
/* 1716 */                 IResponseLine responseLine = j.next();
/* 1717 */                 if (responseLine.getSequence() == item.getPromoSequence() && 
/* 1718 */                   PromoUtilLiverpool.isValidBenefit(item, promotion.getId(), String.valueOf(responseLine.getSequence()))) {
/* 1719 */                   match++;
/*      */                 }
/*      */               } 
/*      */             } 
/*      */             
/* 1724 */             if (match == sizeBenefit) {
/* 1725 */               item.getPromoOptions().add(String.valueOf(cont));
/*      */             }
/*      */           } 
/* 1728 */           cont++;
/*      */         } 
/*      */       } 
/*      */     } 
/*      */   }
/*      */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\ApplyBenefitsItemLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */