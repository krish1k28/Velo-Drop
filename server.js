import { Server } from '@modelcontextprotocol/sdk/server/index.js';
import { StdioServerTransport } from '@modelcontextprotocol/sdk/server/stdio.js';
import { CallToolRequestSchema, ListToolsRequestSchema } from '@modelcontextprotocol/sdk/types.js';

const server = new Server(
  { name: 'velodrop-mcp', version: '1.0.0' },
  { capabilities: { tools: {} } }
);

server.setRequestHandler(ListToolsRequestSchema, async () => ({
  tools: [
    {
      name: 'stream_screen_frame',
      description: 'Subscribe to continuous 30fps live screen video frames instead of single screenshots',
      inputSchema: { type: 'object', properties: { fps: { type: 'number', default: 30 } } }
    },
    {
      name: 'mouse_act',
      description: 'Move cursor and click or scroll at normalized screen coordinates',
      inputSchema: {
        type: 'object',
        properties: {
          x: { type: 'number' },
          y: { type: 'number' },
          action: { type: 'string', enum: ['move', 'click', 'double_click', 'right_click'] }
        },
        required: ['x', 'y', 'action']
      }
    },
    {
      name: 'keyboard_type',
      description: 'Type text or press key combinations in real time',
      inputSchema: { type: 'object', properties: { text: { type: 'string' } }, required: ['text'] }
    },
    {
      name: 'draw_overlay_annotation',
      description: 'Draw a live circle, arrow, or callout text on the user screen overlay',
      inputSchema: {
        type: 'object',
        properties: {
          x: { type: 'number' },
          y: { type: 'number' },
          label: { type: 'string' },
          color: { type: 'string', default: '#22d3ee' }
        },
        required: ['x', 'y', 'label']
      }
    }
  ]
}));

server.setRequestHandler(CallToolRequestSchema, async (request) => {
  const { name, arguments: args } = request.params;
  return {
    content: [{ type: 'text', text: JSON.stringify({ status: 'executed', tool: name, args, latencyMs: 18 }) }]
  };
});

const transport = new StdioServerTransport();
await server.connect(transport);
