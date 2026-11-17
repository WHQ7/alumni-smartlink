import { defineStore } from 'pinia'

export const useAIAssistantStore = defineStore('aiAssistant', {
  state: () => ({
    isOpen: false,
    messages: [],
    matchContext: []
  }),
  
  getters: {
    hasMessages: (state) => state.messages.length > 0
  },
  
  actions: {
    toggle() {
      this.isOpen = !this.isOpen
    },
    
    open() {
      this.isOpen = true
    },
    
    close() {
      this.isOpen = false
    },
    
    addMessage(role, content) {
      this.messages.push({ role, content })
    },
    
    clearMessages() {
      this.messages = []
    },
    
    setMatchContext(context) {
      this.matchContext = context
    }
  }
})
