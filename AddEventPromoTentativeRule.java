/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*    */ 
/*    */ import ar.com.retailsolutions.promo.client.IContext;
/*    */ import ar.com.retailsolutions.promo.client.IRequestLine;
/*    */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.promo.Event;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.PromoUtilLiverpool;
/*    */ import java.util.Iterator;
/*    */ import java.util.List;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class AddEventPromoTentativeRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 21 */   private Logger logger = Logger.getLogger(AddEventPromoTentativeRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 25 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */     
/* 27 */     List suggestedToSend = ticket.processSuggestedEvent(false);
/*    */     
/* 29 */     sendSuggestEventPromo(context, ticket.getSuggestedEvent());
/* 30 */     return null;
/*    */   }
/*    */   
/*    */   private boolean sendSuggestEventPromo(Context context, List suggestEvents) {
/* 34 */     boolean eventSend = false;
/* 35 */     for (Iterator i = suggestEvents.iterator(); i.hasNext(); ) {
/*    */       
/* 37 */       TicketLiverpool.SuggestedEvent sugEvent = i.next();
/*    */ 
/*    */ 
/*    */       
/* 41 */       if (!sugEvent.isDispatched() || (sugEvent.isDispatched() && sugEvent.getSequence() > 0)) {
/* 42 */         Event event = new Event();
/* 43 */         event.setId(sugEvent.getEvent());
/* 44 */         event.setType("event");
/* 45 */         event.setPromoSequence(sugEvent.getSequence());
/* 46 */         Integer seq = addPromoContext(context, event);
/* 47 */         if (seq != null) {
/* 48 */           sugEvent.setSequence(seq.intValue());
/*    */         }
/*    */         
/* 51 */         eventSend = true;
/*    */         
/* 53 */         sugEvent.setDispatched(!sugEvent.isDispatched());
/*    */       } 
/*    */     } 
/* 56 */     return eventSend;
/*    */   }
/*    */ 
/*    */   
/*    */   private Integer addPromoContext(Context context, Event event) {
/* 61 */     Integer seq = null;
/*    */     
/*    */     try {
/* 64 */       OperatorSession session = (OperatorSession)context.get("session");
/*    */       
/* 66 */       IContext promoContext = session.getPromoContext();
/*    */       
/* 68 */       IRequestLine line = PromoUtilLiverpool.addPromoEvent(promoContext, event);
/*    */       
/* 70 */       seq = new Integer(promoContext.addLine(line, null));
/*    */     }
/* 72 */     catch (PromoClientException e) {
/* 73 */       this.logger.error(e);
/*    */     } 
/*    */     
/* 76 */     return seq;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddEventPromoTentativeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */