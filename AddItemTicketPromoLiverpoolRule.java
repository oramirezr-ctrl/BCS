/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*     */ 
/*     */ import ar.com.retailsolutions.promo.client.IContext;
/*     */ import ar.com.retailsolutions.promo.client.IRequestLine;
/*     */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.business.rules.promo.AddItemTicketPromoRule;
/*     */ import com.synthesis.bridge.bcore.business.util.AlgorithmsUtils;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.items.OptionGroupSelected;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PromoUtilLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.fwk.retailmodel.impl.Terminal;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.log4j.Logger;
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
/*     */ public class AddItemTicketPromoLiverpoolRule
/*     */   extends AddItemTicketPromoRule
/*     */ {
/*  39 */   static final Logger logger = Logger.getLogger(AddItemTicketPromoLiverpoolRule.class);
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean resolveDiscountable(ItemTicketLiverpool itemTicket, boolean isKiosko) {
/*  45 */     return isKiosko ? itemTicket.isDiscountableSBB() : itemTicket.isDiscountable();
/*     */   }
/*     */ 
/*     */   
/*     */   public String doIt(Context context) {
/*  50 */     if (context.get("updateItemList") != null) {
/*  51 */       doItUpdate(context);
/*     */     } else {
/*  53 */       (new ContextAssertions(context)).mandatory("itemTicket", ItemTicket.class);
/*     */       
/*  55 */       OperatorSession session = (OperatorSession)context.get("session");
/*     */       
/*  57 */       Transaction tx = (session.getSerializedTransaction() != null) ? session.getSerializedTransaction().getTransaction() : null;
/*  58 */       ItemTicketLiverpool itemTicket = (ItemTicketLiverpool)context.get("itemTicket");
/*     */ 
/*     */       
/*  61 */       if ((tx == null || !tx.getContigencyFlag().booleanValue()) && 
/*  62 */         mustAddPromoItemTicket((ItemTicket)itemTicket, context)) {
/*     */         
/*  64 */         Terminal terminal = session.getTerminal();
/*  65 */         Integer storeId = terminal.getStoreId();
/*  66 */         Integer itemSellingPriceNumber = AlgorithmsUtils.getSpecialSellingPriceNumber(context);
/*  67 */         IContext promoContext = session.getPromoContext();
/*  68 */         boolean itemVoid = itemTicket.isVoiding();
/*  69 */         List voidedItems = itemTicket.getVoidedItems();
/*  70 */         DecimalNumber quantity = itemTicket.getQuantity();
/*     */         
/*  72 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  73 */         boolean isKiosko = Util.isKioskoTerminal(context, terminalDao);
/*     */         
/*  75 */         if (promoContext != null) {
/*     */           try {
/*  77 */             String qty = "";
/*     */ 
/*     */ 
/*     */             
/*  81 */             boolean discountable = resolveDiscountable(itemTicket, isKiosko);
/*  82 */             if (itemVoid && voidedItems != null && quantity != null) {
/*  83 */               Iterator anulados = voidedItems.iterator();
/*  84 */               while (anulados.hasNext()) {
/*  85 */                 ItemTicket itemEvaluado = anulados.next();
/*  86 */                 int promoseq = itemEvaluado.getPromoSequence();
/*  87 */                 promoContext.removeLine(promoseq);
/*     */                 
/*  89 */                 if (itemEvaluado.getRemainingQuantity().greater(DecimalNumber.ZERO)) {
/*     */                   
/*  91 */                   DecimalNumber priceCorrecto = calculateRightPrice(itemEvaluado.getActualUnitPrice(), itemEvaluado
/*  92 */                       .getRemainingQuantity(), itemEvaluado.getDiscountAmntTotal(), itemEvaluado
/*  93 */                       .getDiscountPerTotal(), itemEvaluado.isReturned(), itemEvaluado
/*  94 */                       .isVoiding());
/*     */ 
/*     */ 
/*     */                   
/*  98 */                   boolean discountableAnulado = resolveDiscountable((ItemTicketLiverpool)itemEvaluado, isKiosko);
/*  99 */                   IRequestLine line = PromoUtilLiverpool.addItem(promoContext, itemEvaluado.getItem(), itemTicket
/* 100 */                       .getActualUnitPrice(), itemTicket.getMagnitude(), itemEvaluado
/* 101 */                       .getRemainingQuantity().toString(), priceCorrecto, storeId, itemSellingPriceNumber, discountableAnulado);
/*     */ 
/*     */ 
/*     */                   
/* 105 */                   int iSeq = promoContext.addLine(line, null);
/* 106 */                   itemEvaluado.setPromoSequence(iSeq);
/*     */                 } 
/*     */               } 
/* 109 */             } else if (itemTicket.getPromoSequence() > 0) {
/* 110 */               qty = (quantity != null) ? quantity.toString() : "0";
/* 111 */               IRequestLine line = PromoUtilLiverpool.addItem(promoContext, itemTicket.getItem(), itemTicket
/* 112 */                   .getActualUnitPrice(), itemTicket.getMagnitude(), qty, itemTicket
/* 113 */                   .getExtendedPrice(), storeId, itemSellingPriceNumber, discountable);
/* 114 */               promoContext.addLine(line, new Integer(itemTicket.getPromoSequence()));
/* 115 */               promoContext = updateOptionGroup(itemTicket, promoContext);
/*     */             
/*     */             }
/* 118 */             else if (((TicketLiverpool)tx).getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_RESTAURANTE) && Util.isActivCobroRestauranteMercaderia(context)) {
/* 119 */               if (Util.isDeptoAllowed(context, itemTicket.getMerchandiseHierarchy()))
/*     */               {
/* 121 */                 addItemToContext(itemTicket, storeId, itemSellingPriceNumber, promoContext, quantity, discountable);
/*     */               }
/*     */             } else {
/* 124 */               if (((TicketLiverpool)tx).getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_LIVERPOOL_XTEND)) {
/* 125 */                 addXtendEvent(promoContext);
/*     */               }
/*     */               
/* 128 */               addItemToContext(itemTicket, storeId, itemSellingPriceNumber, promoContext, quantity, discountable);
/*     */             }
/*     */           
/* 131 */           } catch (PromoClientException e) {
/* 132 */             logger.error(e);
/*     */           } 
/*     */         }
/*     */       } 
/*     */     } 
/* 137 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void addItemToContext(ItemTicketLiverpool itemTicket, Integer storeId, Integer itemSellingPriceNumber, IContext promoContext, DecimalNumber quantity, boolean discountable) throws PromoClientException {
/* 143 */     String qty = (quantity != null) ? quantity.toString() : "0";
/* 144 */     IRequestLine line = PromoUtilLiverpool.addItem(promoContext, itemTicket.getItem(), itemTicket
/* 145 */         .getActualUnitPrice(), itemTicket.getMagnitude(), qty, itemTicket
/* 146 */         .getExtendedPrice(), storeId, itemSellingPriceNumber, discountable);
/* 147 */     int iSeq = promoContext.addLine(line, null);
/* 148 */     itemTicket.setPromoSequence(iSeq);
/*     */   }
/*     */   
/*     */   private void doItUpdate(Context context) {
/* 152 */     (new ContextAssertions(context)).mandatory("updateItemList", List.class)
/* 153 */       .mandatory("session", OperatorSession.class);
/*     */     
/* 155 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/* 157 */     IContext promoContext = session.getPromoContext();
/* 158 */     Terminal terminal = session.getTerminal();
/* 159 */     Integer storeId = terminal.getStoreId();
/* 160 */     Integer itemSellingPriceNumber = AlgorithmsUtils.getSpecialSellingPriceNumber(context);
/* 161 */     List items = (List)context.get("updateItemList");
/*     */     
/* 163 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 164 */     boolean isKiosko = Util.isKioskoTerminal(context, terminalDao);
/*     */     
/* 166 */     Iterator i = items.iterator();
/* 167 */     while (i.hasNext()) {
/* 168 */       ItemTicketLiverpool itemTicket = i.next();
/*     */ 
/*     */       
/* 171 */       if (itemTicket.isVoiding() || itemTicket.getVoidedQuantity().greater(DecimalNumber.ZERO) || Util.isDeptoAllowed(context, itemTicket.getMerchandiseHierarchy())) {
/*     */         continue;
/*     */       }
/*     */ 
/*     */ 
/*     */       
/*     */       try {
/* 178 */         boolean discountable = resolveDiscountable(itemTicket, isKiosko);
/* 179 */         IRequestLine line = PromoUtilLiverpool.addItem(promoContext, itemTicket.getItem(), itemTicket.getActualUnitPrice(), itemTicket
/* 180 */             .getMagnitude(), itemTicket.getRemainingQuantity().toString(), itemTicket.getExtendedPrice(), storeId, itemSellingPriceNumber, discountable);
/*     */         
/* 182 */         promoContext.addLine(line, new Integer(itemTicket.getPromoSequence()));
/* 183 */         promoContext = updateOptionGroup(itemTicket, promoContext);
/* 184 */       } catch (PromoClientException e) {
/* 185 */         logger.error(e, (Throwable)e);
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private IContext updateOptionGroup(ItemTicketLiverpool itemTicket, IContext promoContext) throws PromoClientException {
/* 196 */     if (itemTicket.getOptionsGroupsSelected() != null && itemTicket.getOptionsGroupsSelected().size() > 0) {
/* 197 */       for (int j = 0; j < itemTicket.getOptionsGroupsSelected().size(); j++) {
/* 198 */         OptionGroupSelected optGrp = itemTicket.getOptionsGroupsSelected().get(j);
/* 199 */         IRequestLine lineUpdate = PromoUtilLiverpool.populatePromoItemChange(promoContext, String.valueOf(optGrp.getId()), String.valueOf(optGrp.getOption()));
/* 200 */         promoContext.addNewLine(lineUpdate, itemTicket.getPromoSequence());
/*     */       } 
/*     */     }
/* 203 */     return promoContext;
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
/*     */   private void addXtendEvent(IContext promoContext) throws PromoClientException {
/* 215 */     if (promoContext.getLinesSize() == 0) {
/* 216 */       IRequestLine line = promoContext.getNewLine("event");
/* 217 */       line.addAttribute("type", "EVENT LIVXTEND");
/* 218 */       promoContext.addLine(line, null);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddItemTicketPromoLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */